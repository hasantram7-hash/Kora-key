import type { ClipboardCategory } from '../types';

const DB_NAME = 'kora_keys_local_vault';
const DB_VERSION = 1;
const BLOB_STORE = 'binary_assets';
const KEY_STORE = 'crypto_keys';

function openVaultDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(BLOB_STORE)) {
        db.createObjectStore(BLOB_STORE);
      }
      if (!db.objectStoreNames.contains(KEY_STORE)) {
        db.createObjectStore(KEY_STORE);
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export async function putLocalBlob(key: string, dataUrl: string): Promise<void> {
  const db = await openVaultDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(BLOB_STORE, 'readwrite');
    tx.objectStore(BLOB_STORE).put(dataUrl, key);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function getLocalBlob(key: string): Promise<string | null> {
  const db = await openVaultDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(BLOB_STORE, 'readonly');
    const req = tx.objectStore(BLOB_STORE).get(key);
    req.onsuccess = () => resolve(typeof req.result === 'string' ? req.result : null);
    req.onerror = () => reject(req.error);
  });
}

export async function deleteLocalBlob(key: string): Promise<void> {
  const db = await openVaultDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction(BLOB_STORE, 'readwrite');
    tx.objectStore(BLOB_STORE).delete(key);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

export async function clearAllVaultBlobs(): Promise<void> {
  const db = await openVaultDb();
  return new Promise((resolve, reject) => {
    const tx = db.transaction([BLOB_STORE, KEY_STORE], 'readwrite');
    tx.objectStore(BLOB_STORE).clear();
    tx.objectStore(KEY_STORE).clear();
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
}

// Local Web Crypto AES-GCM key stored separately in IndexedDB (mirrors Android Keystore separation)
async function getOrCreateAesKey(): Promise<CryptoKey | null> {
  if (typeof window === 'undefined' || !window.crypto?.subtle) return null;
  try {
    const db = await openVaultDb();
    const existing = await new Promise<CryptoKey | null>((resolve) => {
      const tx = db.transaction(KEY_STORE, 'readonly');
      const req = tx.objectStore(KEY_STORE).get('clipboard_aes_256_gcm');
      req.onsuccess = () => resolve((req.result as CryptoKey) ?? null);
      req.onerror = () => resolve(null);
    });
    if (existing) return existing;

    const generated = await window.crypto.subtle.generateKey(
      { name: 'AES-GCM', length: 256 },
      false, // non-extractable key handle
      ['encrypt', 'decrypt']
    );
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(KEY_STORE, 'readwrite');
      tx.objectStore(KEY_STORE).put(generated, 'clipboard_aes_256_gcm');
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
    return generated;
  } catch {
    return null;
  }
}

function bytesToBase64(bytes: Uint8Array): string {
  let binary = '';
  for (let i = 0; i < bytes.byteLength; i++) {
    binary += String.fromCharCode(bytes[i]);
  }
  return btoa(binary);
}

export async function encryptLocalText(
  plainText: string
): Promise<{ payload: string; iv: string } | null> {
  const key = await getOrCreateAesKey();
  if (!key) return null;
  try {
    const iv = window.crypto.getRandomValues(new Uint8Array(12));
    const encoded = new TextEncoder().encode(plainText);
    const cipher = await window.crypto.subtle.encrypt({ name: 'AES-GCM', iv }, key, encoded);
    return {
      payload: bytesToBase64(new Uint8Array(cipher)),
      iv: bytesToBase64(iv),
    };
  } catch {
    return null;
  }
}

export function loadJson<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

export function saveJson<T>(key: string, value: T): void {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // Storage quota full or unavailable
  }
}

export function detectClipboardCategory(text: string): ClipboardCategory {
  const trimmed = text.trim();
  if (/^https?:\/\/\S+/i.test(trimmed) || /^www\.\S+\.\S+/i.test(trimmed)) {
    return 'link';
  }
  if (/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/i.test(trimmed)) {
    return 'email';
  }
  if (
    /\b\d{1,5}\s+[A-Za-z0-9.\s]+(street|st|avenue|ave|road|rd|boulevard|blvd|lane|ln|drive|dr|marg|chowk|tole)\b/i.test(
      trimmed
    ) ||
    /\b\d{5}(-\d{4})?\b/.test(trimmed)
  ) {
    return 'address';
  }
  if (trimmed.length > 90 || trimmed.includes('\n')) {
    return 'snippet';
  }
  return 'text';
}

export function formatBytes(bytes?: number): string {
  if (!bytes || bytes <= 0) return '';
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
}

export function formatRelativeTime(timestamp: number): string {
  const diffSec = Math.floor((Date.now() - timestamp) / 1000);
  if (diffSec < 60) return 'Just now';
  const diffMin = Math.floor(diffSec / 60);
  if (diffMin < 60) return `${diffMin}m ago`;
  const diffHr = Math.floor(diffMin / 60);
  if (diffHr < 24) return `${diffHr}h ago`;
  const diffDay = Math.floor(diffHr / 24);
  if (diffDay < 7) return `${diffDay}d ago`;
  return new Date(timestamp).toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
}

export function evaluateLocalMath(expr: string): string | null {
  const cleaned = expr.replace(/[^0-9+\-*/().%\s]/g, '').trim();
  if (!cleaned) return null;
  try {
    // Safe arithmetic-only tokenizer/evaluator (no eval of arbitrary JS)
    const normalized = cleaned.replace(/%/g, '/100');
    if (!/^[0-9+\-*/().\s]+$/.test(normalized)) return null;
    const tokens = normalized.match(/\d+(\.\d+)?|[+\-*/()]/g);
    if (!tokens || tokens.length === 0) return null;

    let pos = 0;
    const peek = () => tokens[pos];
    const consume = () => tokens[pos++];

    const parseExpr = (): number => {
      let left = parseTerm();
      while (peek() === '+' || peek() === '-') {
        const op = consume();
        const right = parseTerm();
        left = op === '+' ? left + right : left - right;
      }
      return left;
    };

    const parseTerm = (): number => {
      let left = parseFactor();
      while (peek() === '*' || peek() === '/') {
        const op = consume();
        const right = parseFactor();
        left = op === '*' ? left * right : left / right;
      }
      return left;
    };

    const parseFactor = (): number => {
      const tok = peek();
      if (tok === '(') {
        consume();
        const val = parseExpr();
        if (peek() === ')') consume();
        return val;
      }
      if (tok === '-') {
        consume();
        return -parseFactor();
      }
      if (tok === '+') {
        consume();
        return parseFactor();
      }
      consume();
      return parseFloat(tok ?? '0');
    };

    const result = parseExpr();
    if (!Number.isFinite(result)) return null;
    return Number.isInteger(result) ? String(result) : result.toFixed(6).replace(/\.?0+$/, '');
  } catch {
    return null;
  }
}
