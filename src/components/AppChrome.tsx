import {
  ClipboardList,
  EyeOff,
  Keyboard,
  Moon,
  Palette,
  Settings,
  Sun,
} from 'lucide-react';
import type { AppRoute, ShellAppearance } from '../types';

interface AppChromeProps {
  route: AppRoute;
  appearance: ShellAppearance;
  incognitoActive: boolean;
  onNavigate: (route: AppRoute) => void;
  onToggleIncognito: () => void;
  onToggleAppearance: () => void;
}

const NAV_ITEMS: { id: AppRoute; label: string; Icon: typeof Keyboard }[] = [
  { id: 'studio', label: 'Keyboard', Icon: Keyboard },
  { id: 'themes', label: 'Themes', Icon: Palette },
  { id: 'clipboard', label: 'Clipboard', Icon: ClipboardList },
  { id: 'settings', label: 'Settings', Icon: Settings },
];

const ROUTE_TITLES: Record<AppRoute, string> = {
  studio: 'Kora Keys',
  themes: 'Themes',
  clipboard: 'Clipboard',
  settings: 'Settings',
};

export function AppTopBar({
  route,
  appearance,
  incognitoActive,
  onNavigate,
  onToggleIncognito,
  onToggleAppearance,
}: AppChromeProps) {
  return (
    <header className="sticky top-0 z-30 h-[52px] shrink-0 border-b border-[var(--hairline)] bg-[var(--surface)]/95 backdrop-blur-md">
      <div className="mx-auto flex h-full max-w-5xl items-center justify-between px-3 sm:px-5">
        <div className="flex min-w-0 items-center gap-2.5">
          <div
            aria-hidden="true"
            className="flex h-7 w-7 shrink-0 items-center justify-center rounded-lg bg-[var(--action-bg)] text-[var(--action-fg)]"
          >
            <span className="font-display text-[13px] font-bold leading-none">K</span>
          </div>
          <span className="truncate font-display text-[16px] font-semibold tracking-tight text-[var(--ink)]">
            {ROUTE_TITLES[route]}
          </span>
        </div>

        {/* Desktop 4-tab switcher */}
        <nav aria-label="Main navigation" className="hidden items-center gap-1 md:flex">
          {NAV_ITEMS.map(({ id, label, Icon }) => {
            const active = route === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => onNavigate(id)}
                className={`inline-flex h-9 items-center gap-1.5 rounded-lg px-3 text-[13px] transition-colors ${
                  active
                    ? 'bg-[var(--surface-subtle)] font-semibold text-[var(--ink)]'
                    : 'text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)]/60 hover:text-[var(--ink)]'
                }`}
              >
                <Icon className="h-4 w-4" />
                {label}
              </button>
            );
          })}
        </nav>

        <div className="flex shrink-0 items-center gap-0.5">
          {route === 'studio' && (
            <button
              type="button"
              aria-label={incognitoActive ? 'Disable incognito mode' : 'Enable incognito mode'}
              onClick={onToggleIncognito}
              className={`flex h-11 w-11 items-center justify-center rounded-xl transition-colors ${
                incognitoActive
                  ? 'bg-[var(--action-bg)] text-[var(--action-fg)]'
                  : 'text-[var(--ink-muted)] hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]'
              }`}
            >
              <EyeOff className="h-[19px] w-[19px]" />
            </button>
          )}
          <button
            type="button"
            aria-label={appearance === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'}
            onClick={onToggleAppearance}
            className="flex h-11 w-11 items-center justify-center rounded-xl text-[var(--ink-muted)] transition-colors hover:bg-[var(--surface-subtle)] hover:text-[var(--ink)]"
          >
            {appearance === 'dark' ? (
              <Sun className="h-[19px] w-[19px]" />
            ) : (
              <Moon className="h-[19px] w-[19px]" />
            )}
          </button>
        </div>
      </div>
    </header>
  );
}

export function AppBottomNav({
  route,
  onNavigate,
}: {
  route: AppRoute;
  onNavigate: (route: AppRoute) => void;
}) {
  return (
    <nav
      aria-label="Bottom navigation"
      className="fixed bottom-0 left-0 right-0 z-40 h-[60px] border-t border-[var(--hairline)] bg-[var(--surface)]/95 backdrop-blur-md md:hidden"
    >
      <div className="grid h-full grid-cols-4 items-center px-1">
        {NAV_ITEMS.map(({ id, label, Icon }) => {
          const active = route === id;
          return (
            <button
              key={id}
              type="button"
              onClick={() => onNavigate(id)}
              className={`flex min-h-[48px] flex-col items-center justify-center gap-0.5 rounded-xl transition-colors ${
                active ? 'text-[var(--ink)]' : 'text-[var(--ink-muted)]'
              }`}
            >
              <span
                className={`flex h-7 w-12 items-center justify-center rounded-full transition-colors ${
                  active ? 'bg-[var(--surface-subtle)]' : ''
                }`}
              >
                <Icon className="h-[20px] w-[20px]" strokeWidth={active ? 2.25 : 1.75} />
              </span>
              <span className={`text-[11px] leading-none ${active ? 'font-semibold' : 'font-medium'}`}>
                {label}
              </span>
            </button>
          );
        })}
      </div>
    </nav>
  );
}
