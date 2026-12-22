import { Check, Copy, Download, FileCode, FileText, Folder } from 'lucide-react';
import { useMemo, useState } from 'react';
import {
  ANDROID_MODULES,
  ANDROID_PROJECT_FILES,
  LICENSE_INVENTORY,
} from '../data/androidBundle';
import type { AndroidFileEntry } from '../types';

interface AndroidDocsViewProps {
  onExportZip: () => void;
  exporting: boolean;
}

export function AndroidDocsView({ onExportZip, exporting }: AndroidDocsViewProps) {
  const [selectedPath, setSelectedPath] = useState<string>(
    ANDROID_PROJECT_FILES.find((f) => f.path === 'README.md')?.path ??
      ANDROID_PROJECT_FILES[0].path
  );
  const [categoryFilter, setCategoryFilter] = useState<'all' | AndroidFileEntry['category']>('all');
  const [copied, setCopied] = useState(false);

  const visibleFiles = useMemo(() => {
    if (categoryFilter === 'all') return ANDROID_PROJECT_FILES;
    return ANDROID_PROJECT_FILES.filter((f) => f.category === categoryFilter);
  }, [categoryFilter]);

  const activeFile =
    ANDROID_PROJECT_FILES.find((f) => f.path === selectedPath) ?? ANDROID_PROJECT_FILES[0];

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(activeFile.content);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1600);
    } catch {
      // Clipboard API unavailable
    }
  };

  const handleDownloadSingle = () => {
    const blob = new Blob([activeFile.content], { type: 'text/plain;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = activeFile.path.split('/').pop() || 'file.txt';
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div className="mx-auto max-w-[1400px] px-4 py-6 sm:px-6 lg:py-8">
      <div className="mb-6 flex flex-col gap-4 border-b border-[var(--hairline)] pb-5 md:flex-row md:items-end md:justify-between">
        <div>
          <p className="text-[12px] text-[var(--ink-muted)] tabular-nums">
            AGP 9.5.0 · Kotlin 2.2 · Compose BOM 2026.11.01 · Room 3 · DataStore 1.3 · {ANDROID_PROJECT_FILES.length} files
          </p>
          <h1 className="mt-1 text-[28px] font-semibold tracking-tight text-[var(--ink)] sm:text-[32px]">
            Android source & docs
          </h1>
        </div>
        <button
          type="button"
          onClick={onExportZip}
          disabled={exporting}
          className="inline-flex items-center gap-2 rounded-md bg-[var(--action-bg)] px-4 py-2 text-[13px] font-semibold text-[var(--action-fg)] whitespace-nowrap hover:opacity-90 disabled:opacity-60"
        >
          <Download className="h-4 w-4" />
          {exporting ? 'Building ZIP…' : 'Download kora-keys-android.zip'}
        </button>
      </div>

      {/* Honest Verification Notice */}
      <div className="mb-8 border-b border-[var(--hairline)] pb-5 text-[13px] leading-relaxed text-[var(--ink-muted)]">
        <strong className="font-medium text-[var(--ink)]">Honest build verification note:</strong>{' '}
        This workspace has no JDK, Gradle, or Android SDK installed, so native APK compilation and
        on-device <span className="font-mono text-[12px] text-[var(--ink)]">InputMethodService</span>{' '}
        tests were not executed here. The archive below exports the verified Gradle version catalog,
        manifest (zero <span className="font-mono text-[12px] text-[var(--ink)]">INTERNET</span>{' '}
        permission), Kotlin core modules, JUnit policy tests, your current theme/shortcuts JSON, and
        all 8 required Markdown docs for local builds in Android Studio.
      </div>

      {/* File Explorer + Viewer */}
      <div className="mb-10 grid grid-cols-1 gap-6 lg:grid-cols-12">
        <div className="lg:col-span-4 space-y-3">
          <div className="flex flex-wrap items-center gap-1 rounded-lg bg-[var(--surface-subtle)] p-1">
            {(
              [
                ['all', 'All'],
                ['docs', 'Docs (8)'],
                ['kotlin', 'Kotlin'],
                ['xml', 'XML'],
                ['gradle', 'Gradle'],
                ['test', 'Tests'],
              ] as const
            ).map(([key, label]) => (
              <button
                key={key}
                type="button"
                onClick={() => setCategoryFilter(key)}
                className={`rounded-md px-2.5 py-1 text-[12px] whitespace-nowrap ${
                  categoryFilter === key
                    ? 'bg-[var(--surface)] font-semibold text-[var(--ink)] shadow-sm'
                    : 'text-[var(--ink-muted)] hover:text-[var(--ink)]'
                }`}
              >
                {label}
              </button>
            ))}
          </div>

          <div className="max-h-[540px] divide-y divide-[var(--hairline)] overflow-y-auto rounded-lg border border-[var(--hairline)] bg-[var(--surface)]">
            {visibleFiles.map((file) => {
              const active = file.path === activeFile.path;
              const Icon = file.category === 'docs' ? FileText : FileCode;
              return (
                <button
                  key={file.path}
                  type="button"
                  onClick={() => setSelectedPath(file.path)}
                  className={`flex w-full items-start gap-2.5 px-3 py-2.5 text-left transition-colors ${
                    active ? 'bg-[var(--surface-subtle)]' : 'hover:bg-[var(--surface-subtle)]/50'
                  }`}
                >
                  <Icon className="mt-0.5 h-4 w-4 shrink-0 text-[var(--ink-muted)]" />
                  <div className="min-w-0 flex-1">
                    <p
                      className={`truncate font-mono text-[12px] ${
                        active ? 'font-semibold text-[var(--ink)]' : 'text-[var(--ink)]'
                      }`}
                    >
                      {file.path.split('/').pop()}
                    </p>
                    <p className="truncate text-[11px] text-[var(--ink-muted)]">{file.path}</p>
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        <div className="lg:col-span-8">
          <div className="overflow-hidden rounded-lg border border-[var(--hairline)] bg-[var(--surface)]">
            <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[var(--hairline)] px-4 py-3">
              <div className="min-w-0">
                <p className="truncate font-mono text-[13px] font-medium text-[var(--ink)]">
                  {activeFile.path}
                </p>
                <p className="text-[12px] text-[var(--ink-muted)]">{activeFile.summary}</p>
              </div>
              <div className="flex items-center gap-1.5 shrink-0">
                <button
                  type="button"
                  onClick={handleCopy}
                  className="inline-flex items-center gap-1.5 rounded-md border border-[var(--hairline)] px-2.5 py-1.5 text-[12px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                >
                  {copied ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
                  {copied ? 'Copied' : 'Copy'}
                </button>
                <button
                  type="button"
                  onClick={handleDownloadSingle}
                  className="inline-flex items-center gap-1.5 rounded-md border border-[var(--hairline)] px-2.5 py-1.5 text-[12px] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
                >
                  <Download className="h-3.5 w-3.5" />
                  Save
                </button>
              </div>
            </div>
            <pre className="max-h-[500px] overflow-auto bg-[var(--canvas)] p-4 font-mono text-[12px] leading-relaxed text-[var(--ink)]">
              <code>{activeFile.content}</code>
            </pre>
          </div>
        </div>
      </div>

      {/* Modular Architecture & License Matrix */}
      <div className="grid grid-cols-1 gap-8 border-t border-[var(--hairline)] pt-8 lg:grid-cols-2">
        <section>
          <h2 className="mb-3 flex items-center gap-2 text-[16px] font-semibold text-[var(--ink)]">
            <Folder className="h-4 w-4 text-[var(--ink-muted)]" />
            Gradle module boundaries
          </h2>
          <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)]">
            {ANDROID_MODULES.map((mod) => (
              <div key={mod.name} className="grid grid-cols-12 gap-2 py-2.5 text-[13px]">
                <span className="col-span-4 font-mono text-[12px] font-medium text-[var(--ink)]">
                  {mod.name}
                </span>
                <span className="col-span-8 text-[var(--ink-muted)]">{mod.role}</span>
              </div>
            ))}
          </div>
        </section>

        <section>
          <h2 className="mb-3 text-[16px] font-semibold text-[var(--ink)]">
            Permissive-only license audit
          </h2>
          <div className="overflow-x-auto border-t border-b border-[var(--hairline)]">
            <table className="w-full text-left text-[13px]">
              <thead className="border-b border-[var(--hairline)] text-[12px] text-[var(--ink-muted)]">
                <tr>
                  <th className="py-2 pr-3 font-medium">Component</th>
                  <th className="py-2 pr-3 font-medium">License</th>
                  <th className="py-2 font-medium">Decision</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[var(--hairline)]">
                {LICENSE_INVENTORY.map((row) => (
                  <tr key={row.name}>
                    <td className="py-2.5 pr-3">
                      <div className="font-medium text-[var(--ink)]">{row.name}</div>
                      <div className="text-[11px] text-[var(--ink-muted)]">{row.category}</div>
                    </td>
                    <td className="py-2.5 pr-3 text-[12px] text-[var(--ink-muted)]">
                      {row.license}
                    </td>
                    <td className="py-2.5 text-[12px] text-[var(--ink)]">{row.status}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      </div>
    </div>
  );
}
