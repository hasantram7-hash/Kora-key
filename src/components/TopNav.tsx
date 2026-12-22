import { Menu, X } from 'lucide-react';
import { useState } from 'react';
import type { AppRoute } from '../types';

interface TopNavProps {
  route: AppRoute;
  onNavigate: (route: AppRoute) => void;
  onExportZip: () => void;
  exporting: boolean;
}

const NAV_ITEMS: { id: AppRoute; label: string }[] = [
  { id: 'studio', label: 'Studio' },
  { id: 'themes', label: 'Themes' },
  { id: 'clipboard', label: 'Clipboard' },
  { id: 'settings', label: 'Settings' },
  { id: 'docs', label: 'Android Docs' },
];

export function TopNav({ route, onNavigate, onExportZip, exporting }: TopNavProps) {
  const [mobileOpen, setMobileOpen] = useState(false);

  const handleNav = (id: AppRoute) => {
    onNavigate(id);
    setMobileOpen(false);
  };

  return (
    <header className="sticky top-0 z-40 border-b border-[var(--hairline)] bg-[var(--surface)]/95 backdrop-blur-sm">
      <div className="mx-auto flex h-14 max-w-[1400px] items-center justify-between gap-8 px-4 sm:px-6">
        {/* Zone 1: Single-line brand wordmark */}
        <button
          type="button"
          onClick={() => handleNav('studio')}
          className="font-display text-[17px] font-semibold tracking-tight text-[var(--ink)] whitespace-nowrap shrink-0 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[var(--ink)]"
        >
          Kora Keys
        </button>

        {/* Zone 2: 5 clean single-line text links */}
        <nav aria-label="Primary navigation" className="hidden md:flex items-center gap-7">
          {NAV_ITEMS.map((item) => {
            const active = route === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => handleNav(item.id)}
                className={`relative py-1.5 text-[14px] whitespace-nowrap shrink-0 transition-colors focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-[var(--ink)] ${
                  active
                    ? 'font-semibold text-[var(--ink)]'
                    : 'font-normal text-[var(--ink-muted)] hover:text-[var(--ink)]'
                }`}
              >
                {item.label}
                {active && (
                  <span
                    aria-hidden="true"
                    className="absolute inset-x-0 -bottom-[15px] h-[2px] bg-[var(--ink)]"
                  />
                )}
              </button>
            );
          })}
        </nav>

        {/* Zone 3: 1 primary action (+ mobile menu toggle) */}
        <div className="flex items-center gap-2 shrink-0">
          <button
            type="button"
            onClick={onExportZip}
            disabled={exporting}
            className="rounded-md bg-[var(--action-bg)] px-4 py-2 text-[13px] font-semibold text-[var(--action-fg)] whitespace-nowrap shrink-0 transition-opacity hover:opacity-90 disabled:opacity-60 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[var(--ink)]"
          >
            {exporting ? 'Preparing…' : 'Export Project'}
          </button>
          <button
            type="button"
            aria-label={mobileOpen ? 'Close navigation menu' : 'Open navigation menu'}
            onClick={() => setMobileOpen((prev) => !prev)}
            className="inline-flex h-10 w-10 items-center justify-center rounded-md text-[var(--ink)] md:hidden hover:bg-[var(--surface-subtle)]"
          >
            {mobileOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
          </button>
        </div>
      </div>

      {mobileOpen && (
        <nav
          aria-label="Mobile navigation"
          className="border-t border-[var(--hairline)] bg-[var(--surface)] px-4 py-2 md:hidden"
        >
          <div className="flex flex-col">
            {NAV_ITEMS.map((item) => {
              const active = route === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => handleNav(item.id)}
                  className={`flex min-h-[44px] items-center justify-between border-b border-[var(--hairline)] last:border-b-0 text-left text-[15px] ${
                    active ? 'font-semibold text-[var(--ink)]' : 'text-[var(--ink-muted)]'
                  }`}
                >
                  <span>{item.label}</span>
                  {active && <span className="text-[12px] text-[var(--ink-muted)]">Active</span>}
                </button>
              );
            })}
          </div>
        </nav>
      )}
    </header>
  );
}
