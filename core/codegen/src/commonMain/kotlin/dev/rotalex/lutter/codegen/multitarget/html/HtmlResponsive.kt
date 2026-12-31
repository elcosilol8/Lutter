package dev.rotalex.lutter.codegen.multitarget.html

/**
 * Responsive behaviour for generated pages: width breakpoints at 480, 768,
 * 1024 and 1280 pixels, a container query for cards in narrow columns,
 * reduced-motion and forced-colours adaptations, and print rules that hide
 * navigation chrome.
 */
public object HtmlResponsive {
    /** Breakpoint, container, motion and forced-colours rules. */
    public val responsiveCss: String = """@media (max-width: 479px) {
  .mt-main, .mt-scaffold__content {
    padding-inline: var(--spacing-sm);
  }
  .mt-grid {
    gap: var(--spacing-sm);
  }
  .mt-top-bar__title {
    font-size: 1.125rem;
  }
  .mt-button {
    padding-inline: 18px;
  }
  .mt-dialog {
    max-width: calc(100vw - 32px);
  }
  .mt-fab {
    inset-inline-end: var(--spacing-sm);
    bottom: calc(var(--spacing-sm) + env(safe-area-inset-bottom));
  }
  h1.mt-text {
    font-size: 1.75rem;
  }
}
@media (min-width: 480px) and (max-width: 767px) {
  .mt-grid {
    gap: var(--spacing-md);
  }
  .mt-card {
    padding: var(--spacing-lg);
  }
}
@media (min-width: 768px) {
  .mt-main, .mt-scaffold__content {
    padding-inline: var(--spacing-lg);
  }
  .mt-bottom-bar {
    justify-content: center;
    gap: var(--spacing-xl);
  }
  .mt-bottom-bar__item {
    flex: 0 1 160px;
  }
  .mt-tab {
    flex: 0 1 auto;
    padding-inline: var(--spacing-lg);
  }
  .mt-dialog {
    max-width: 560px;
  }
}
@media (min-width: 1024px) {
  .mt-main, .mt-scaffold__content {
    padding-inline: var(--spacing-xl);
  }
  .mt-list-item {
    padding-inline: var(--spacing-lg);
  }
  .mt-fab {
    inset-inline-end: var(--spacing-xl);
    bottom: var(--spacing-xl);
  }
}
@media (min-width: 1280px) {
  body {
    font-size: 1.0625rem;
  }
}
@container (max-width: 420px) {
  .mt-card {
    padding: var(--spacing-sm);
    border-radius: var(--radius-medium);
  }
  .mt-row {
    flex-wrap: wrap;
  }
}
.mt-container {
  container-type: inline-size;
}
@media (prefers-reduced-motion: reduce) {
 *, *::before, *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
    scroll-behavior: auto !important;
  }
}
@media (forced-colors: active) {
  .mt-button, .mt-chip, .mt-fab, .mt-badge {
    forced-color-adjust: none;
    border: 1px solid ButtonText;
  }
  .mt-card, .mt-dialog, .mt-text-field {
    border: 1px solid CanvasText;
  }
  .mt-progress__bar {
    background-color: Highlight;
  }
  :focus-visible {
    outline-color: Highlight;
  }
}
@media (hover: none) {
  .mt-button:hover, .mt-chip:hover, a.mt-card:hover {
    box-shadow: none;
    filter: none;
  }
}"""

    /** Print rules hiding navigation and floating actions. */
    public val printCss: String = """@media print {
  .mt-top-bar, .mt-bottom-bar, .mt-fab, .mt-skip-link, .mt-tablist {
    display: none !important;
  }
  body {
    background-color: #ffffff;
    color: #000000;
    font-size: 11pt;
  }
  .mt-main, .mt-scaffold__content {
    max-width: none;
    padding: 0;
  }
  .mt-card {
    border: 1px solid #999999;
    box-shadow: none;
    break-inside: avoid;
  }
  .mt-grid {
    gap: 12pt;
  }
  a {
    color: #000000;
    text-decoration: underline;
  }
  .mt-scroll {
    overflow: visible;
  }
}"""
}
