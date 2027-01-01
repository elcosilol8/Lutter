package dev.rotalex.lutter.codegen.multitarget.html

/**
 * The generated stylesheet, split into named sections so the backend can
 * assemble styles.css deterministically and tests can assert on individual
 * sections. Structural layout uses flexbox for stacks and bars, grid for
 * boxes and grids, logical properties for RTL safety, and custom properties
 * from theme.css for every colour, radius and spacing value.
 */
public object HtmlCss {
    /** Reset, page shell, focus and selection rules. */
    public val baseCss: String = """*, *::before, *::after {
  box-sizing: border-box;
}
html {
  -webkit-text-size-adjust: 100%;
  scroll-behavior: smooth;
}
body {
  margin: 0;
  font-family: var(--font-family);
  font-size: var(--font-size-body);
  line-height: var(--line-height-body);
  color: var(--color-on-background);
  background-color: var(--color-background);
  min-height: 100dvh;
}
img, svg, video {
  max-width: 100%;
  display: block;
}
button, input, select, textarea {
  font: inherit;
  color: inherit;
}
button {
  cursor: pointer;
  background: none;
  border: none;
  padding: 0;
}
button:disabled, input:disabled, select:disabled, textarea:disabled {
  cursor: not-allowed;
  opacity: 0.55;
}
a {
  color: var(--color-primary);
  text-decoration: none;
}
a:hover {
  text-decoration: underline;
}
:focus-visible {
  outline: 3px solid var(--color-primary);
  outline-offset: 2px;
  border-radius: 4px;
}
::selection {
  background-color: var(--color-primary-container);
  color: var(--color-on-primary-container);
}
.mt-page {
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
}
.mt-main {
  flex: 1 1 auto;
  width: 100%;
  max-width: var(--content-max-width);
  margin-inline: auto;
  padding-inline: var(--spacing-md);
}
.mt-hidden, [hidden] {
  display: none !important;
}
.mt-disabled {
  opacity: 0.55;
  pointer-events: none;
}
.mt-icon-sprite {
  position: absolute;
  width: 0;
  height: 0;
  overflow: hidden;
}
.mt-visually-hidden {
  position: absolute;
  width: 1px;
  height: 1px;
  margin: -1px;
  padding: 0;
  overflow: hidden;
  clip: rect(0 0 0 0);
  white-space: nowrap;
  border: 0;
}
.mt-skip-link {
  position: absolute;
  inset-inline-start: var(--spacing-md);
  top: -100px;
  z-index: 100;
  padding: var(--spacing-sm) var(--spacing-md);
  background-color: var(--color-primary);
  color: var(--color-on-primary);
  border-radius: 0 0 var(--radius-small) var(--radius-small);
  transition: top 160ms ease;
}
.mt-skip-link:focus {
  top: 0;
}"""

    /** Per-kind component rules for every node kind. */
    public val kindCss: String = """.mt-column {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  min-width: 0;
}
.mt-row {
  display: flex;
  flex-direction: row;
  align-items: center;
  min-width: 0;
}
.mt-box {
  position: relative;
  display: grid;
  min-width: 0;
}
.mt-box > * {
  grid-area: 1 / 1;
}
.mt-text {
  margin: 0;
  overflow-wrap: break-word;
}
h1.mt-text {
  font-size: var(--font-size-display);
  line-height: 1.15;
  font-weight: 700;
}
h2.mt-text {
  font-size: var(--font-size-headline);
  line-height: 1.25;
  font-weight: 700;
}
h3.mt-text {
  font-size: var(--font-size-title);
  line-height: 1.3;
  font-weight: 600;
}
.mt-text--caption {
  font-size: var(--font-size-caption);
  color: var(--color-on-surface-variant);
}
.mt-text--label {
  font-size: 0.875rem;
  font-weight: 600;
  letter-spacing: 0.02em;
}
.mt-text--mono {
  font-family: var(--font-family-mono);
}
.mt-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
  min-height: var(--touch-target);
  padding: 10px 24px;
  border-radius: var(--radius-full);
  background-color: var(--color-primary);
  color: var(--color-on-primary);
  font-weight: 600;
  text-align: center;
  transition: filter 120ms ease, box-shadow 120ms ease, transform 80ms ease;
}
.mt-button:hover:not(:disabled) {
  filter: brightness(1.06);
  box-shadow: 0 2px 8px var(--color-shadow);
  text-decoration: none;
}
.mt-button:active:not(:disabled) {
  transform: scale(0.98);
}
.mt-button--outlined {
  background-color: transparent;
  color: var(--color-primary);
  border: 1px solid var(--color-outline);
}
.mt-button--text {
  background-color: transparent;
  color: var(--color-primary);
  padding-inline: var(--spacing-md);
}
.mt-button--tonal {
  background-color: var(--color-secondary-container);
  color: var(--color-on-secondary-container);
}
.mt-button--danger {
  background-color: var(--color-error);
  color: var(--color-on-error);
}
.mt-button--full {
  width: 100%;
}
.mt-image {
  object-fit: cover;
  border-radius: var(--radius-medium);
  background-color: var(--color-surface-variant);
}
.mt-image--contain {
  object-fit: contain;
}
.mt-image--fill {
  object-fit: fill;
}
.mt-image-placeholder {
  display: grid;
  place-items: center;
  min-height: 120px;
  border: 1px dashed var(--color-outline-variant);
  border-radius: var(--radius-medium);
  color: var(--color-on-surface-variant);
  background-color: var(--color-surface-variant);
}
.mt-icon {
  display: inline-grid;
  place-items: center;
  flex: none;
  color: inherit;
}
.mt-icon-svg {
  flex: none;
}
.mt-card {
  display: flex;
  flex-direction: column;
  background-color: var(--color-surface);
  color: var(--color-on-surface);
  border-radius: var(--radius-large);
  border: 1px solid var(--color-outline-variant);
  padding: var(--spacing-md);
  overflow: hidden;
}
.mt-card--elevated {
  border-color: transparent;
  box-shadow: 0 1px 3px var(--color-shadow), 0 4px 12px var(--color-shadow);
}
.mt-card--filled {
  background-color: var(--color-surface-variant);
  border-color: transparent;
}
a.mt-card:hover, button.mt-card:hover {
  box-shadow: 0 4px 16px var(--color-shadow);
  text-decoration: none;
}
.mt-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
}
.mt-list--divided > .mt-list-item + .mt-list-item {
  border-top: 1px solid var(--color-outline-variant);
}
.mt-list-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  min-height: 56px;
  padding: var(--spacing-sm) var(--spacing-md);
  color: inherit;
  text-align: start;
  width: 100%;
}
a.mt-list-item:hover, button.mt-list-item:hover {
  background-color: var(--color-surface-variant);
  text-decoration: none;
}
.mt-list-item__text {
  flex: 1 1 auto;
  min-width: 0;
  display: flex;
  flex-direction: column;
}
.mt-list-item__supporting {
  color: var(--color-on-surface-variant);
  font-size: 0.875rem;
}
.mt-list-item__trailing {
  flex: none;
  color: var(--color-on-surface-variant);
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-xs);
}
.mt-top-bar {
  position: sticky;
  top: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  min-height: var(--top-bar-height);
  padding-inline: var(--spacing-md);
  padding-top: env(safe-area-inset-top);
  background-color: var(--color-surface);
  color: var(--color-on-surface);
  border-bottom: 1px solid var(--color-outline-variant);
}
.mt-top-bar__title {
  flex: 1 1 auto;
  min-width: 0;
  font-size: var(--font-size-title);
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.mt-top-bar__actions {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-xs);
  flex: none;
}
.mt-bottom-bar {
  position: sticky;
  bottom: 0;
  z-index: 40;
  display: flex;
  align-items: stretch;
  justify-content: space-around;
  min-height: var(--bottom-bar-height);
  padding-bottom: env(safe-area-inset-bottom);
  background-color: var(--color-surface);
  color: var(--color-on-surface);
  border-top: 1px solid var(--color-outline-variant);
}
.mt-bottom-bar__item {
  flex: 1 1 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  padding: var(--spacing-xs);
  color: var(--color-on-surface-variant);
  font-size: var(--font-size-caption);
  border-radius: var(--radius-medium);
}
.mt-bottom-bar__item:hover {
  text-decoration: none;
  color: var(--color-on-surface);
}
.mt-bottom-bar__item.mt-selected, .mt-bottom-bar__item[aria-current="page"] {
  color: var(--color-on-secondary-container);
}
.mt-bottom-bar__item.mt-selected .mt-icon, .mt-bottom-bar__item[aria-current="page"] .mt-icon {
  background-color: var(--color-secondary-container);
  border-radius: var(--radius-full);
  padding: 4px 16px;
}
.mt-tabs {
  display: flex;
  flex-direction: column;
}
.mt-tablist {
  display: flex;
  gap: var(--spacing-xs);
  border-bottom: 1px solid var(--color-outline-variant);
  overflow-x: auto;
  scrollbar-width: none;
}
.mt-tablist::-webkit-scrollbar {
  display: none;
}
.mt-tab {
  flex: 1 1 0;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-sm);
  min-height: var(--touch-target);
  padding: var(--spacing-sm) var(--spacing-md);
  color: var(--color-on-surface-variant);
  font-weight: 600;
  border-bottom: 3px solid transparent;
  white-space: nowrap;
}
.mt-tab[aria-selected="true"] {
  color: var(--color-primary);
  border-bottom-color: var(--color-primary);
}
.mt-tab:hover {
  color: var(--color-on-surface);
}
.mt-tabpanel {
  padding-block: var(--spacing-md);
}
.mt-chip {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-xs);
  min-height: 36px;
  padding: 6px 14px;
  border-radius: var(--radius-small);
  border: 1px solid var(--color-outline-variant);
  background-color: var(--color-surface);
  color: var(--color-on-surface);
  font-size: 0.875rem;
  font-weight: 500;
  transition: background-color 120ms ease, border-color 120ms ease;
}
.mt-chip:hover:not(:disabled) {
  background-color: var(--color-surface-variant);
}
.mt-chip.mt-selected, .mt-chip[aria-checked="true"] {
  background-color: var(--color-secondary-container);
  color: var(--color-on-secondary-container);
  border-color: transparent;
}
.mt-fab {
  position: fixed;
  inset-inline-end: var(--spacing-md);
  bottom: calc(var(--spacing-md) + env(safe-area-inset-bottom));
  z-index: 50;
  display: inline-grid;
  place-items: center;
  width: var(--fab-size);
  height: var(--fab-size);
  border-radius: var(--radius-large);
  background-color: var(--color-primary-container);
  color: var(--color-on-primary-container);
  box-shadow: 0 4px 12px var(--color-shadow), 0 8px 24px var(--color-shadow);
  transition: transform 120ms ease, box-shadow 120ms ease;
}
.mt-fab:hover {
  transform: translateY(-2px);
  text-decoration: none;
}
.mt-fab--extended {
  width: auto;
  padding-inline: var(--spacing-lg);
  display: inline-flex;
  gap: var(--spacing-sm);
  font-weight: 600;
}
.mt-dialog {
  border: none;
  border-radius: var(--radius-extra-large);
  padding: 0;
  max-width: min(560px, calc(100vw - 48px));
  width: 100%;
  background-color: var(--color-surface);
  color: var(--color-on-surface);
  box-shadow: 0 12px 40px var(--color-shadow);
}
.mt-dialog::backdrop {
  background-color: var(--color-scrim);
}
.mt-dialog__content {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
  padding: var(--spacing-lg);
}
.mt-dialog__title {
  font-size: var(--font-size-headline);
  font-weight: 600;
  margin: 0;
}
.mt-dialog__actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-sm);
  flex-wrap: wrap;
}
.mt-spacer {
  flex: none;
}
.mt-divider {
  border: none;
  border-top: 1px solid var(--color-outline-variant);
  margin: 0;
  width: 100%;
}
.mt-divider--vertical {
  border-top: none;
  border-inline-start: 1px solid var(--color-outline-variant);
  width: 0;
  align-self: stretch;
}
.mt-progress {
  width: 100%;
  height: 6px;
  border-radius: var(--radius-full);
  background-color: var(--color-surface-variant);
  overflow: hidden;
  position: relative;
}
.mt-progress__bar {
  height: 100%;
  border-radius: inherit;
  background-color: var(--color-primary);
  transition: width 240ms ease;
}
.mt-progress--indeterminate .mt-progress__bar {
  width: 40%;
  animation: mt-progress-sweep 1.4s ease-in-out infinite;
}
@keyframes mt-progress-sweep {
  0% { transform: translateX(-110%); }
  60% { transform: translateX(180%); }
  100% { transform: translateX(260%); }
}
.mt-progress--circular {
  width: 48px;
  height: 48px;
  background: none;
}
.mt-progress__ring {
  transform: rotate(-90deg);
  transform-origin: center;
}
.mt-progress--circular.mt-progress--indeterminate .mt-progress__ring {
  animation: mt-progress-spin 1.2s linear infinite;
}
@keyframes mt-progress-spin {
  to { transform: rotate(270deg); }
}
.mt-avatar {
  display: inline-grid;
  place-items: center;
  flex: none;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  background-color: var(--color-primary-container);
  color: var(--color-on-primary-container);
  font-weight: 600;
  font-size: 0.875rem;
  text-transform: uppercase;
}
.mt-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.mt-avatar--small {
  width: 32px;
  height: 32px;
  font-size: 0.75rem;
}
.mt-avatar--large {
  width: 64px;
  height: 64px;
  font-size: 1.25rem;
}
.mt-badge {
  display: inline-grid;
  place-items: center;
  min-width: 18px;
  height: 18px;
  padding-inline: 5px;
  border-radius: var(--radius-full);
  background-color: var(--color-error);
  color: var(--color-on-error);
  font-size: 0.6875rem;
  font-weight: 700;
  line-height: 1;
}
.mt-badge--dot {
  min-width: 8px;
  width: 8px;
  height: 8px;
  padding: 0;
}
.mt-scaffold {
  display: flex;
  flex-direction: column;
  min-height: 100dvh;
}
.mt-scaffold__content {
  flex: 1 1 auto;
  width: 100%;
  max-width: var(--content-max-width);
  margin-inline: auto;
  min-height: 0;
}
.mt-scroll {
  overflow-y: auto;
  overscroll-behavior: contain;
  scrollbar-gutter: stable;
  min-height: 0;
}
.mt-scroll--horizontal {
  overflow-y: hidden;
  overflow-x: auto;
}
.mt-scroll__inner {
  display: flex;
  flex-direction: column;
}
.mt-scroll--horizontal .mt-scroll__inner {
  flex-direction: row;
}
.mt-grid {
  display: grid;
  gap: var(--spacing-md);
  align-items: stretch;
}
.mt-conditional {
  display: contents;
}
.mt-repeat {
  display: contents;
}
.mt-component-instance {
  display: contents;
}
.mt-empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-xl) var(--spacing-md);
  color: var(--color-on-surface-variant);
  text-align: center;
}
.mt-unknown {
  border: 1px dashed var(--color-error);
  border-radius: var(--radius-small);
  padding: var(--spacing-sm);
}"""

    /** Form control rules: fields, switch, checkbox and slider. */
    public val formCss: String = """.mt-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.mt-field__label {
  font-size: 0.875rem;
  font-weight: 600;
  color: var(--color-on-surface);
}
.mt-field__hint {
  font-size: var(--font-size-caption);
  color: var(--color-on-surface-variant);
}
.mt-field__error {
  font-size: var(--font-size-caption);
  color: var(--color-error);
  font-weight: 500;
}
.mt-text-field {
  width: 100%;
  min-height: 56px;
  padding: 14px 16px;
  border: 1px solid var(--color-outline);
  border-radius: var(--radius-small);
  background-color: var(--color-surface);
  color: var(--color-on-surface);
  transition: border-color 120ms ease, box-shadow 120ms ease;
}
.mt-text-field::placeholder {
  color: var(--color-on-surface-variant);
  opacity: 0.8;
}
.mt-text-field:hover:not(:disabled) {
  border-color: var(--color-on-surface);
}
.mt-text-field:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px var(--color-primary-container);
}
.mt-text-field[aria-invalid="true"] {
  border-color: var(--color-error);
}
.mt-text-field--filled {
  background-color: var(--color-surface-variant);
  border: none;
  border-bottom: 2px solid var(--color-outline);
  border-radius: var(--radius-small) var(--radius-small) 0 0;
}
textarea.mt-text-field {
  min-height: 96px;
  resize: vertical;
}
.mt-switch {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-md);
  min-height: var(--touch-target);
  cursor: pointer;
  user-select: none;
}
.mt-switch__input {
  position: absolute;
  opacity: 0;
  width: 1px;
  height: 1px;
}
.mt-switch__track {
  position: relative;
  flex: none;
  width: 52px;
  height: 32px;
  border-radius: var(--radius-full);
  border: 2px solid var(--color-outline);
  background-color: var(--color-surface-variant);
  transition: background-color 160ms ease, border-color 160ms ease;
}
.mt-switch__thumb {
  position: absolute;
  top: 50%;
  inset-inline-start: 6px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background-color: var(--color-outline);
  transform: translateY(-50%);
  transition: inset-inline-start 160ms ease, width 160ms ease, height 160ms ease, background-color 160ms ease;
}
.mt-switch__input:checked + .mt-switch__track {
  background-color: var(--color-primary);
  border-color: var(--color-primary);
}
.mt-switch__input:checked + .mt-switch__track .mt-switch__thumb {
  inset-inline-start: 26px;
  width: 20px;
  height: 20px;
  background-color: var(--color-on-primary);
}
.mt-switch__input:focus-visible + .mt-switch__track {
  outline: 3px solid var(--color-primary);
  outline-offset: 2px;
}
.mt-switch__input:disabled + .mt-switch__track {
  opacity: 0.5;
}
.mt-checkbox {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-md);
  min-height: var(--touch-target);
  cursor: pointer;
  user-select: none;
}
.mt-checkbox__input {
  appearance: none;
  flex: none;
  width: 22px;
  height: 22px;
  margin: 0;
  border: 2px solid var(--color-on-surface-variant);
  border-radius: 3px;
  background-color: transparent;
  display: grid;
  place-items: center;
  cursor: pointer;
  transition: background-color 120ms ease, border-color 120ms ease;
}
.mt-checkbox__input::after {
  content: "";
  width: 12px;
  height: 12px;
  transform: scale(0);
  transition: transform 120ms ease;
  background-color: var(--color-on-primary);
  clip-path: polygon(14% 44%, 0 65%, 50% 100%, 100% 16%, 80% 0%, 43% 62%);
}
.mt-checkbox__input:checked, .mt-checkbox__input:indeterminate {
  background-color: var(--color-primary);
  border-color: var(--color-primary);
}
.mt-checkbox__input:checked::after {
  transform: scale(1);
}
.mt-checkbox__input:indeterminate::after {
  transform: scale(1);
  clip-path: inset(42% 8%);
}
.mt-slider-field {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.mt-slider {
  appearance: none;
  width: 100%;
  height: 32px;
  background: transparent;
  cursor: pointer;
}
.mt-slider::-webkit-slider-runnable-track {
  height: 6px;
  border-radius: var(--radius-full);
  background: linear-gradient(to right, var(--color-primary) var(--mt-slider-fill, 50%), var(--color-surface-variant) var(--mt-slider-fill, 50%));
}
.mt-slider::-webkit-slider-thumb {
  appearance: none;
  width: 22px;
  height: 22px;
  margin-top: -8px;
  border-radius: 50%;
  border: none;
  background-color: var(--color-primary);
  box-shadow: 0 1px 4px var(--color-shadow);
}
.mt-slider::-moz-range-track {
  height: 6px;
  border-radius: var(--radius-full);
  background-color: var(--color-surface-variant);
}
.mt-slider::-moz-range-progress {
  height: 6px;
  border-radius: var(--radius-full);
  background-color: var(--color-primary);
}
.mt-slider::-moz-range-thumb {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: none;
  background-color: var(--color-primary);
}
.mt-slider__value {
  font-variant-numeric: tabular-nums;
  color: var(--color-on-surface-variant);
  font-size: 0.875rem;
}
.mt-form {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}
.mt-required-mark {
  color: var(--color-error);
  margin-inline-start: 2px;
}"""
}
