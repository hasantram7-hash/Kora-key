import {
  ArrowDown,
  ArrowUp,
  Check,
  ClipboardList,
  Copy,
  Edit3,
  FolderPlus,
  ImagePlus,
  Pin,
  Plus,
  Search,
  Send,
  Star,
  Trash2,
  X,
} from 'lucide-react';
import { useMemo, useRef, useState } from 'react';
import { formatBytes, formatRelativeTime } from '../lib/storage';
import type {
  ClipboardCategory,
  ClipboardEntry,
  ClipboardFolder,
  InputFieldType,
} from '../types';

interface ClipboardViewProps {
  entries: ClipboardEntry[];
  folders: ClipboardFolder[];
  imageBlobCache: Record<string, string>;
  activeInputType: InputFieldType;
  onAddTextClip: (title: string, content: string, folderId: string | null, pinned: boolean) => void;
  onImportImage: (file: File, title?: string) => void;
  onTogglePin: (id: string) => void;
  onMovePin: (id: string, dir: -1 | 1) => void;
  onToggleFavorite: (id: string) => void;
  onUpdateEntry: (id: string, patch: Partial<ClipboardEntry>) => void;
  onDeleteEntries: (ids: string[]) => void;
  onClearHistory: () => void;
  onAddFolder: (name: string) => void;
  onDeleteFolder: (id: string) => void;
  onPasteToStudio: (entry: ClipboardEntry) => void;
}

type FilterKey = 'all' | 'pinned' | 'favorites' | ClipboardCategory;

export function ClipboardView({
  entries,
  folders,
  imageBlobCache,
  onAddTextClip,
  onImportImage,
  onTogglePin,
  onMovePin,
  onToggleFavorite,
  onUpdateEntry,
  onDeleteEntries,
  onClearHistory,
  onAddFolder,
  onDeleteFolder,
  onPasteToStudio,
}: ClipboardViewProps) {
  const fileRef = useRef<HTMLInputElement>(null);
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState<FilterKey>('all');
  const [folderFilter, setFolderFilter] = useState<string>('all');
  const [editingEntry, setEditingEntry] = useState<ClipboardEntry | null>(null);
  const [previewEntry, setPreviewEntry] = useState<ClipboardEntry | null>(null);
  const [newClipTitle, setNewClipTitle] = useState('');
  const [newClipContent, setNewClipContent] = useState('');
  const [newClipFolder, setNewClipFolder] = useState<string>('');
  const [newFolderName, setNewFolderName] = useState('');
  const [showAddForm, setShowAddForm] = useState(false);
  const [showFolderInput, setShowFolderInput] = useState(false);
  const [copiedId, setCopiedId] = useState<string | null>(null);

  const filteredEntries = useMemo(() => {
    const q = search.trim().toLowerCase();
    return entries
      .filter((e) => {
        if (filter === 'pinned' && !e.pinned) return false;
        if (filter === 'favorites' && !e.favorite) return false;
        if (
          filter !== 'all' &&
          filter !== 'pinned' &&
          filter !== 'favorites' &&
          e.category !== filter
        ) {
          return false;
        }
        if (folderFilter !== 'all' && e.folderId !== folderFilter) return false;
        if (q) {
          return (
            e.title.toLowerCase().includes(q) ||
            e.content.toLowerCase().includes(q)
          );
        }
        return true;
      })
      .sort((a, b) => {
        if (a.pinned !== b.pinned) return a.pinned ? -1 : 1;
        if (a.pinned && b.pinned) return a.pinOrder - b.pinOrder;
        return b.createdAt - a.createdAt;
      });
  }, [entries, filter, folderFilter, search]);

  const handleCopyAgain = async (entry: ClipboardEntry) => {
    if (entry.kind === 'text') {
      try {
        await navigator.clipboard.writeText(entry.content);
      } catch {
        // Ignore restricted clipboard
      }
      setCopiedId(entry.id);
      window.setTimeout(() => setCopiedId(null), 1400);
    }
  };

  const handleImageInput = (e: React.ChangeEvent<HTMLInputElement>) => {
    const files = Array.from(e.target.files ?? []);
    files.forEach((f) => {
      if (f.type.startsWith('image/')) onImportImage(f);
    });
    e.target.value = '';
  };

  return (
    <div className="mx-auto max-w-4xl px-3 py-4 sm:px-5 sm:py-6">
      {/* Search & Primary Actions */}
      <div className="mb-3 flex items-center gap-2">
        <div className="relative min-w-0 flex-1">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-[var(--ink-muted)]" />
          <input
            type="search"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search clips..."
            className="h-11 w-full rounded-xl border border-[var(--hairline)] bg-[var(--surface)] pl-9 pr-3 text-[14px] text-[var(--ink)] placeholder:text-[var(--ink-muted)] outline-none focus:border-[var(--ink)]"
          />
        </div>
        <input
          ref={fileRef}
          type="file"
          accept="image/png,image/jpeg,image/webp,image/gif"
          multiple
          onChange={handleImageInput}
          className="hidden"
        />
        <button
          type="button"
          aria-label="Import image"
          onClick={() => fileRef.current?.click()}
          className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl border border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink)] hover:bg-[var(--surface-subtle)]"
        >
          <ImagePlus className="h-[18px] w-[18px]" />
        </button>
        <button
          type="button"
          onClick={() => setShowAddForm((prev) => !prev)}
          className="inline-flex h-11 shrink-0 items-center gap-1 rounded-xl bg-[var(--action-bg)] px-3.5 text-[13px] font-semibold text-[var(--action-fg)] hover:opacity-90"
        >
          <Plus className="h-4 w-4" />
          Add
        </button>
      </div>

      {/* Add Clip Form */}
      {showAddForm && (
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (!newClipContent.trim()) return;
            onAddTextClip(
              newClipTitle.trim() || newClipContent.trim().slice(0, 32),
              newClipContent,
              newClipFolder || null,
              false
            );
            setNewClipTitle('');
            setNewClipContent('');
            setNewClipFolder('');
            setShowAddForm(false);
          }}
          className="mb-4 space-y-2.5 rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] p-3.5"
        >
          <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
            <input
              type="text"
              value={newClipTitle}
              onChange={(e) => setNewClipTitle(e.target.value)}
              placeholder="Title (optional)"
              className="h-11 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 text-[14px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
            />
            {folders.length > 0 && (
              <select
                value={newClipFolder}
                onChange={(e) => setNewClipFolder(e.target.value)}
                className="h-11 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 text-[14px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
              >
                <option value="">No folder</option>
                {folders.map((f) => (
                  <option key={f.id} value={f.id}>
                    {f.name}
                  </option>
                ))}
              </select>
            )}
          </div>
          <textarea
            rows={3}
            required
            value={newClipContent}
            onChange={(e) => setNewClipContent(e.target.value)}
            placeholder="Text or snippet..."
            className="w-full rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2.5 text-[14px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
          />
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={() => setShowAddForm(false)}
              className="h-10 rounded-xl border border-[var(--hairline)] px-4 text-[13px] text-[var(--ink-muted)]"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="h-10 rounded-xl bg-[var(--action-bg)] px-4 text-[13px] font-semibold text-[var(--action-fg)]"
            >
              Save
            </button>
          </div>
        </form>
      )}

      {/* Compact Filter Strip */}
      <div className="mb-3 flex items-center gap-1.5 overflow-x-auto pb-1">
        {(
          [
            ['all', 'All'],
            ['pinned', 'Pinned'],
            ['favorites', 'Starred'],
            ['image', 'Images'],
            ['link', 'Links'],
            ['text', 'Text'],
          ] as [FilterKey, string][]
        ).map(([key, label]) => (
          <button
            key={key}
            type="button"
            onClick={() => {
              setFilter(key);
              setFolderFilter('all');
            }}
            className={`min-h-[36px] shrink-0 rounded-xl border px-3 text-[12px] whitespace-nowrap transition-colors ${
              filter === key && folderFilter === 'all'
                ? 'border-[var(--ink)] bg-[var(--action-bg)] font-semibold text-[var(--action-fg)]'
                : 'border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink-muted)] hover:text-[var(--ink)]'
            }`}
          >
            {label}
          </button>
        ))}
        {folders.map((folder) => (
          <div key={folder.id} className="inline-flex shrink-0 items-center">
            <button
              type="button"
              onClick={() => {
                setFolderFilter(folder.id);
                setFilter('all');
              }}
              className={`min-h-[36px] rounded-l-xl border border-r-0 px-3 text-[12px] whitespace-nowrap ${
                folderFilter === folder.id
                  ? 'border-[var(--ink)] bg-[var(--action-bg)] font-semibold text-[var(--action-fg)]'
                  : 'border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink-muted)]'
              }`}
            >
              {folder.name}
            </button>
            <button
              type="button"
              aria-label={`Delete folder ${folder.name}`}
              onClick={() => {
                if (folderFilter === folder.id) setFolderFilter('all');
                onDeleteFolder(folder.id);
              }}
              className={`flex min-h-[36px] w-8 items-center justify-center rounded-r-xl border ${
                folderFilter === folder.id
                  ? 'border-[var(--ink)] bg-[var(--action-bg)] text-[var(--action-fg)]'
                  : 'border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink-muted)]'
              }`}
            >
              <X className="h-3 w-3" />
            </button>
          </div>
        ))}
        <button
          type="button"
          aria-label="New folder"
          onClick={() => setShowFolderInput((p) => !p)}
          className="inline-flex min-h-[36px] w-9 shrink-0 items-center justify-center rounded-xl border border-[var(--hairline)] bg-[var(--surface)] text-[var(--ink-muted)] hover:text-[var(--ink)]"
        >
          <FolderPlus className="h-4 w-4" />
        </button>
      </div>

      {showFolderInput && (
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (!newFolderName.trim()) return;
            onAddFolder(newFolderName.trim());
            setNewFolderName('');
            setShowFolderInput(false);
          }}
          className="mb-3 flex gap-2"
        >
          <input
            type="text"
            value={newFolderName}
            onChange={(e) => setNewFolderName(e.target.value)}
            placeholder="Folder name..."
            className="h-10 min-w-0 flex-1 rounded-xl border border-[var(--hairline)] bg-[var(--surface)] px-3 text-[13px] outline-none focus:border-[var(--ink)]"
          />
          <button
            type="submit"
            className="h-10 rounded-xl bg-[var(--action-bg)] px-4 text-[13px] font-semibold text-[var(--action-fg)]"
          >
            Create
          </button>
        </form>
      )}

      {/* Entries List / Empty State */}
      {filteredEntries.length === 0 ? (
        <div className="flex flex-col items-center justify-center rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] px-6 py-16 text-center">
          <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-2xl bg-[var(--surface-subtle)] text-[var(--ink-muted)]">
            <ClipboardList className="h-6 w-6" />
          </div>
          <p className="text-[15px] font-semibold text-[var(--ink)]">
            {entries.length === 0 ? 'Clipboard is empty' : 'No matching clips'}
          </p>
          <p className="mt-1 text-[13px] text-[var(--ink-muted)]">
            {entries.length === 0
              ? 'Save text snippets or import an image.'
              : 'Try a different search or filter.'}
          </p>
          {entries.length === 0 && (
            <div className="mt-5 flex items-center gap-2">
              <button
                type="button"
                onClick={() => setShowAddForm(true)}
                className="inline-flex h-11 items-center gap-1.5 rounded-xl bg-[var(--action-bg)] px-4 text-[13px] font-semibold text-[var(--action-fg)]"
              >
                <Plus className="h-4 w-4" />
                Add clip
              </button>
              <button
                type="button"
                onClick={() => fileRef.current?.click()}
                className="inline-flex h-11 items-center gap-1.5 rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-4 text-[13px] font-medium text-[var(--ink)]"
              >
                <ImagePlus className="h-4 w-4" />
                Import image
              </button>
            </div>
          )}
        </div>
      ) : (
        <div className="space-y-2">
          {filteredEntries.map((entry) => {
            const imgUrl = entry.imageBlobKey ? imageBlobCache[entry.imageBlobKey] : undefined;
            const folderName = entry.folderId
              ? folders.find((f) => f.id === entry.folderId)?.name
              : null;

            return (
              <article
                key={entry.id}
                className="rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] p-3.5"
              >
                <div className="flex items-start gap-3">
                  {entry.kind === 'image' && (
                    <button
                      type="button"
                      onClick={() => setPreviewEntry(entry)}
                      className="h-14 w-14 shrink-0 overflow-hidden rounded-xl border border-[var(--hairline)] bg-[var(--surface-subtle)]"
                    >
                      {imgUrl ? (
                        <img
                          src={imgUrl}
                          alt={entry.title}
                          referrerPolicy="no-referrer"
                          className="h-full w-full object-cover"
                        />
                      ) : (
                        <span className="flex h-full w-full items-center justify-center text-[10px] text-[var(--ink-muted)]">
                          IMG
                        </span>
                      )}
                    </button>
                  )}

                  <div className="min-w-0 flex-1">
                    <div className="flex items-center justify-between gap-2">
                      <h3 className="truncate text-[14px] font-semibold text-[var(--ink)]">
                        {entry.title}
                      </h3>
                      <span className="shrink-0 text-[11px] text-[var(--ink-muted)] tabular-nums">
                        {formatRelativeTime(entry.createdAt)}
                      </span>
                    </div>
                    {entry.kind === 'image' ? (
                      <p className="mt-0.5 text-[12px] text-[var(--ink-muted)] tabular-nums">
                        {entry.imageDimensions ?? 'Image'}
                        {entry.imageSizeBytes ? ` · ${formatBytes(entry.imageSizeBytes)}` : ''}
                      </p>
                    ) : (
                      <p className="mt-1 line-clamp-2 break-words text-[13px] text-[var(--ink-muted)]">
                        {entry.content}
                      </p>
                    )}
                    {(entry.pinned || folderName) && (
                      <p className="mt-1 text-[11px] text-[var(--ink-muted)]">
                        {[entry.pinned ? 'Pinned' : null, folderName].filter(Boolean).join(' · ')}
                      </p>
                    )}
                  </div>
                </div>

                <div className="mt-3 flex flex-wrap items-center justify-between gap-1 border-t border-[var(--hairline)] pt-2">
                  <button
                    type="button"
                    onClick={() => onPasteToStudio(entry)}
                    className="inline-flex h-9 items-center gap-1.5 rounded-xl bg-[var(--surface-subtle)] px-3 text-[12px] font-semibold text-[var(--ink)] hover:opacity-85"
                  >
                    <Send className="h-3.5 w-3.5" />
                    Insert
                  </button>
                  <div className="flex items-center gap-0.5">
                    {entry.kind === 'text' && (
                      <button
                        type="button"
                        aria-label="Copy"
                        onClick={() => handleCopyAgain(entry)}
                        className="flex h-9 w-9 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                      >
                        {copiedId === entry.id ? <Check className="h-4 w-4" /> : <Copy className="h-4 w-4" />}
                      </button>
                    )}
                    <button
                      type="button"
                      aria-label={entry.pinned ? 'Unpin' : 'Pin'}
                      onClick={() => onTogglePin(entry.id)}
                      className={`flex h-9 w-9 items-center justify-center rounded-lg ${
                        entry.pinned
                          ? 'bg-[var(--action-bg)] text-[var(--action-fg)]'
                          : 'text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]'
                      }`}
                    >
                      <Pin className="h-3.5 w-3.5" />
                    </button>
                    {entry.pinned && (
                      <>
                        <button
                          type="button"
                          aria-label="Move up"
                          onClick={() => onMovePin(entry.id, -1)}
                          className="flex h-9 w-8 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)]"
                        >
                          <ArrowUp className="h-3.5 w-3.5" />
                        </button>
                        <button
                          type="button"
                          aria-label="Move down"
                          onClick={() => onMovePin(entry.id, 1)}
                          className="flex h-9 w-8 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)]"
                        >
                          <ArrowDown className="h-3.5 w-3.5" />
                        </button>
                      </>
                    )}
                    <button
                      type="button"
                      aria-label="Favorite"
                      onClick={() => onToggleFavorite(entry.id)}
                      className={`flex h-9 w-9 items-center justify-center rounded-lg ${
                        entry.favorite ? 'text-[var(--ink)]' : 'text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)]'
                      }`}
                    >
                      <Star className={`h-3.5 w-3.5 ${entry.favorite ? 'fill-current' : ''}`} />
                    </button>
                    <button
                      type="button"
                      aria-label="Edit"
                      onClick={() => setEditingEntry(entry)}
                      className="flex h-9 w-9 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
                    >
                      <Edit3 className="h-3.5 w-3.5" />
                    </button>
                    <button
                      type="button"
                      aria-label="Delete"
                      onClick={() => onDeleteEntries([entry.id])}
                      className="flex h-9 w-9 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-red-500/10 hover:text-red-500"
                    >
                      <Trash2 className="h-3.5 w-3.5" />
                    </button>
                  </div>
                </div>
              </article>
            );
          })}

          {entries.some((e) => !e.pinned) && (
            <div className="pt-2 text-center">
              <button
                type="button"
                onClick={onClearHistory}
                className="min-h-[40px] rounded-xl px-4 text-[12px] text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
              >
                Clear unpinned history
              </button>
            </div>
          )}
        </div>
      )}

      {/* Edit Modal */}
      {editingEntry && (
        <div
          role="dialog"
          aria-modal="true"
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4 backdrop-blur-sm"
        >
          <div className="w-full max-w-md rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] p-5 shadow-xl">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-[16px] font-semibold text-[var(--ink)]">Edit clip</h2>
              <button
                type="button"
                aria-label="Close"
                onClick={() => setEditingEntry(null)}
                className="flex h-9 w-9 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)]"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
            <div className="space-y-3">
              <input
                type="text"
                value={editingEntry.title}
                onChange={(e) => setEditingEntry({ ...editingEntry, title: e.target.value })}
                placeholder="Title"
                className="h-11 w-full rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 text-[14px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
              />
              {folders.length > 0 && (
                <select
                  value={editingEntry.folderId ?? ''}
                  onChange={(e) =>
                    setEditingEntry({ ...editingEntry, folderId: e.target.value || null })
                  }
                  className="h-11 w-full rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 text-[14px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
                >
                  <option value="">No folder</option>
                  {folders.map((f) => (
                    <option key={f.id} value={f.id}>
                      {f.name}
                    </option>
                  ))}
                </select>
              )}
              {editingEntry.kind === 'text' && (
                <textarea
                  rows={4}
                  value={editingEntry.content}
                  onChange={(e) =>
                    setEditingEntry({ ...editingEntry, content: e.target.value })
                  }
                  className="w-full rounded-xl border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2.5 text-[14px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
                />
              )}
            </div>
            <div className="mt-4 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setEditingEntry(null)}
                className="h-10 rounded-xl border border-[var(--hairline)] px-4 text-[13px] text-[var(--ink-muted)]"
              >
                Cancel
              </button>
              <button
                type="button"
                onClick={() => {
                  onUpdateEntry(editingEntry.id, {
                    title: editingEntry.title,
                    folderId: editingEntry.folderId,
                    content: editingEntry.content,
                  });
                  setEditingEntry(null);
                }}
                className="h-10 rounded-xl bg-[var(--action-bg)] px-4 text-[13px] font-semibold text-[var(--action-fg)]"
              >
                Save
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Image Preview Modal */}
      {previewEntry && (
        <div
          role="dialog"
          aria-modal="true"
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 p-4 backdrop-blur-sm"
          onClick={() => setPreviewEntry(null)}
        >
          <div
            className="w-full max-w-lg overflow-hidden rounded-2xl border border-[var(--hairline)] bg-[var(--surface)] shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="flex items-center justify-between border-b border-[var(--hairline)] px-4 py-3">
              <h3 className="truncate text-[15px] font-semibold text-[var(--ink)]">
                {previewEntry.title}
              </h3>
              <button
                type="button"
                aria-label="Close"
                onClick={() => setPreviewEntry(null)}
                className="flex h-9 w-9 items-center justify-center rounded-lg text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)]"
              >
                <X className="h-5 w-5" />
              </button>
            </div>
            <div className="flex max-h-[60vh] items-center justify-center bg-[var(--canvas)] p-4">
              {previewEntry.imageBlobKey && imageBlobCache[previewEntry.imageBlobKey] ? (
                <img
                  src={imageBlobCache[previewEntry.imageBlobKey]}
                  alt={previewEntry.title}
                  referrerPolicy="no-referrer"
                  className="max-h-[54vh] rounded-lg object-contain"
                />
              ) : (
                <p className="text-[13px] text-[var(--ink-muted)]">Image unavailable</p>
              )}
            </div>
            <div className="flex justify-end gap-2 border-t border-[var(--hairline)] px-4 py-3">
              <button
                type="button"
                onClick={() => {
                  onPasteToStudio(previewEntry);
                  setPreviewEntry(null);
                }}
                className="h-10 rounded-xl bg-[var(--action-bg)] px-4 text-[13px] font-semibold text-[var(--action-fg)]"
              >
                Insert
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
