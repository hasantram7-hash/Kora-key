import { ArrowLeft, ArrowRight, Check, X } from 'lucide-react';
import { useState } from 'react';
import { LANGUAGE_META } from '../data/keyboardLayouts';
import { soundEngine } from '../lib/soundEngine';
import type { AppSettings, KeyboardTheme, LanguageId, SoundProfile } from '../types';

interface OnboardingModalProps {
  open: boolean;
  settings: AppSettings;
  allThemes: KeyboardTheme[];
  onClose: () => void;
  onComplete: () => void;
  onUpdateSettings: (patch: Partial<AppSettings>) => void;
  onUpdateSound: (patch: Partial<AppSettings['sound']>) => void;
}

export function OnboardingModal({
  open,
  settings,
  allThemes,
  onClose,
  onComplete,
  onUpdateSettings,
  onUpdateSound,
}: OnboardingModalProps) {
  const [step, setStep] = useState(0);
  const [testText, setTestText] = useState('');

  if (!open) return null;

  const totalSteps = 6;
  const finish = () => {
    onComplete();
    onClose();
    setStep(0);
  };

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-label="Kora Keys setup guide"
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/55 p-4"
    >
      <div className="flex max-h-[90vh] w-full max-w-xl flex-col overflow-hidden rounded-xl border border-[var(--hairline)] bg-[var(--surface)] shadow-2xl">
        <div className="flex items-center justify-between border-b border-[var(--hairline)] px-5 py-4">
          <div className="text-[12px] text-[var(--ink-muted)] tabular-nums">
            Setup guide · Step {step + 1} of {totalSteps}
          </div>
          <button
            type="button"
            aria-label="Close setup guide"
            onClick={onClose}
            className="p-1 text-[var(--ink-muted)] hover:text-[var(--ink)]"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        <div className="flex-1 overflow-y-auto px-6 py-6">
          {step === 0 && (
            <div className="space-y-3">
              <h2 className="text-[24px] font-semibold tracking-tight text-[var(--ink)]">
                Welcome to Kora Keys
              </h2>
              <p className="text-[14px] leading-relaxed text-[var(--ink-muted)]">
                A monochrome, offline-first Android keyboard built around fast native input,
                local customization, and an encrypted clipboard vault. Zero accounts, zero Firebase,
                and zero telemetry.
              </p>
              <p className="text-[13px] text-[var(--ink-muted)]">
                In Android, Kora Keys walks through explicit system enablement without silently
                changing your default keyboard.
              </p>
            </div>
          )}

          {step === 1 && (
            <div className="space-y-3">
              <h2 className="text-[22px] font-semibold tracking-tight text-[var(--ink)]">
                Honest privacy notice
              </h2>
              <p className="text-[14px] leading-relaxed text-[var(--ink-muted)]">
                Any Android keyboard technically receives keystroke events from the currently
                focused app while active. What matters is what the keyboard retains and transmits.
              </p>
              <ul className="space-y-2 border-t border-[var(--hairline)] pt-3 text-[13px] text-[var(--ink)]">
                <li>· Requests no INTERNET permission in AndroidManifest.xml.</li>
                <li>· Disables suggestions, learning, and clipboard capture in password fields.</li>
                <li>· Stores clipboard records and photos strictly inside app-private local storage.</li>
                <li>· Never uses Accessibility Services, screen recording, or hidden gallery scans.</li>
              </ul>
            </div>
          )}

          {step === 2 && (
            <div className="space-y-4">
              <h2 className="text-[22px] font-semibold tracking-tight text-[var(--ink)]">
                Enable in Android Settings
              </h2>
              <div className="divide-y divide-[var(--hairline)] border-t border-b border-[var(--hairline)] text-[13px]">
                <div className="py-3">
                  <p className="font-semibold text-[var(--ink)]">1. Enable Kora Keys</p>
                  <p className="mt-0.5 text-[var(--ink-muted)]">
                    Open System → Languages & input → On-screen keyboard → Manage on-screen
                    keyboards, then toggle Kora Keys on.
                  </p>
                </div>
                <div className="py-3">
                  <p className="font-semibold text-[var(--ink)]">2. Choose as default input method</p>
                  <p className="mt-0.5 text-[var(--ink-muted)]">
                    Tap the keyboard switcher button (or use Android’s Input Method Picker) and
                    select Kora Keys. You can switch back at any time.
                  </p>
                </div>
              </div>
            </div>
          )}

          {step === 3 && (
            <div className="space-y-4">
              <h2 className="text-[22px] font-semibold tracking-tight text-[var(--ink)]">
                Choose a theme
              </h2>
              <div className="grid grid-cols-2 gap-2.5 sm:grid-cols-4">
                {allThemes.slice(0, 8).map((t) => {
                  const active = t.id === settings.activeThemeId;
                  return (
                    <button
                      key={t.id}
                      type="button"
                      onClick={() => onUpdateSettings({ activeThemeId: t.id })}
                      className={`flex flex-col gap-1.5 rounded-lg border p-2 text-left ${
                        active ? 'border-[var(--ink)]' : 'border-[var(--hairline)]'
                      }`}
                    >
                      <div
                        className="flex h-10 w-full items-end gap-1 rounded p-1.5"
                        style={{ backgroundColor: t.boardBg }}
                      >
                        <span className="h-3 flex-1 rounded-sm" style={{ backgroundColor: t.keyBg }} />
                        <span className="h-3 w-4 rounded-sm" style={{ backgroundColor: t.accentBg }} />
                      </div>
                      <span className="truncate text-[11px] font-medium text-[var(--ink)]">
                        {t.name}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {step === 4 && (
            <div className="space-y-5">
              <h2 className="text-[22px] font-semibold tracking-tight text-[var(--ink)]">
                Sound & languages
              </h2>
              <div className="grid grid-cols-3 gap-2">
                {(['soft', 'mechanical', 'bubble', 'digital', 'typewriter', 'silent'] as SoundProfile[]).map(
                  (profile) => (
                    <button
                      key={profile}
                      type="button"
                      onClick={() => {
                        onUpdateSound({ profile, enabled: profile !== 'silent' });
                        soundEngine.play(profile, 0.65, 'char');
                      }}
                      className={`rounded-md border px-2.5 py-2 text-[12px] capitalize ${
                        settings.sound.profile === profile
                          ? 'border-[var(--ink)] bg-[var(--action-bg)] font-medium text-[var(--action-fg)]'
                          : 'border-[var(--hairline)] text-[var(--ink)]'
                      }`}
                    >
                      {profile}
                    </button>
                  )
                )}
              </div>

              <div className="flex flex-wrap gap-2">
                {(['en_US', 'hi_IN', 'ne_NP'] as LanguageId[]).map((lang) => (
                  <button
                    key={lang}
                    type="button"
                    onClick={() => onUpdateSettings({ activeLanguage: lang })}
                    className={`rounded-md border px-3 py-1.5 text-[13px] ${
                      settings.activeLanguage === lang
                        ? 'border-[var(--ink)] bg-[var(--surface-subtle)] font-semibold text-[var(--ink)]'
                        : 'border-[var(--hairline)] text-[var(--ink-muted)]'
                    }`}
                  >
                    {LANGUAGE_META[lang].name} ({LANGUAGE_META[lang].nativeName})
                  </button>
                ))}
              </div>
            </div>
          )}

          {step === 5 && (
            <div className="space-y-4">
              <h2 className="text-[22px] font-semibold tracking-tight text-[var(--ink)]">
                Quick typing test
              </h2>
              <p className="text-[13px] text-[var(--ink-muted)]">
                Try typing a quick note below, or finish to jump straight into the live Android
                IME simulator.
              </p>
              <input
                type="text"
                value={testText}
                onChange={(e) => setTestText(e.target.value)}
                placeholder="Type here to verify your setup…"
                className="w-full rounded-md border border-[var(--hairline)] bg-[var(--canvas)] px-3 py-2.5 text-[14px] text-[var(--ink)] outline-none focus:border-[var(--ink)]"
              />
              <div className="flex items-center gap-2 text-[12px] text-[var(--ink-muted)]">
                <Check className="h-4 w-4 text-[var(--ink)]" />
                <span>Preferences saved locally on this device.</span>
              </div>
            </div>
          )}
        </div>

        <div className="flex items-center justify-between border-t border-[var(--hairline)] px-5 py-3.5">
          <button
            type="button"
            disabled={step === 0}
            onClick={() => setStep((s) => Math.max(0, s - 1))}
            className="inline-flex items-center gap-1 rounded-md border border-[var(--hairline)] px-3 py-2 text-[13px] text-[var(--ink)] disabled:opacity-40"
          >
            <ArrowLeft className="h-4 w-4" />
            Back
          </button>
          {step < totalSteps - 1 ? (
            <button
              type="button"
              onClick={() => setStep((s) => Math.min(totalSteps - 1, s + 1))}
              className="inline-flex items-center gap-1 rounded-md bg-[var(--action-bg)] px-4 py-2 text-[13px] font-semibold text-[var(--action-fg)]"
            >
              Next
              <ArrowRight className="h-4 w-4" />
            </button>
          ) : (
            <button
              type="button"
              onClick={finish}
              className="inline-flex items-center gap-1.5 rounded-md bg-[var(--action-bg)] px-4 py-2 text-[13px] font-semibold text-[var(--action-fg)]"
            >
              <Check className="h-4 w-4" />
              Open studio
            </button>
          )}
        </div>
      </div>
    </div>
  );
}
