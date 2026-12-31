package dev.rotalex.lutter.codegen.multitarget.html

/**
 * Utility classes complementing the per-kind stylesheet: spacing stacks,
 * text treatments, visibility helpers for breakpoints, and elevation
 * shadows matching the inline elevation scale.
 */
public object HtmlUtilities {
    /** Utility stylesheet section appended to styles.css. */
    public val utilityCss: String =
        """
.mt-stack-sm > * + * {
  margin-top: var(--spacing-sm);
}
.mt-stack-md > * + * {
  margin-top: var(--spacing-md);
}
.mt-stack-lg > * + * {
  margin-top: var(--spacing-lg);
}
.mt-cluster {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-sm);
  align-items: center;
}
.mt-center {
  display: grid;
  place-items: center;
}
.mt-text-center {
  text-align: center;
}
.mt-text-end {
  text-align: end;
}
.mt-text-muted {
  color: var(--color-on-surface-variant);
}
.mt-text-error {
  color: var(--color-error);
}
.mt-text-success {
  color: var(--color-success);
}
.mt-text-truncate {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.mt-full-width {
  width: 100%;
}
.mt-full-height {
  height: 100%;
}
.mt-elevation-1 {
  box-shadow: 0 1px 3px var(--color-shadow);
}
.mt-elevation-2 {
  box-shadow: 0 2px 6px var(--color-shadow), 0 4px 12px var(--color-shadow);
}
.mt-elevation-3 {
  box-shadow: 0 4px 12px var(--color-shadow), 0 8px 24px var(--color-shadow);
}
.mt-rounded-sm {
  border-radius: var(--radius-small);
}
.mt-rounded-md {
  border-radius: var(--radius-medium);
}
.mt-rounded-lg {
  border-radius: var(--radius-large);
}
.mt-rounded-full {
  border-radius: var(--radius-full);
}
@media (max-width: 767px) {
  .mt-hide-mobile {
    display: none !important;
  }
}
@media (min-width: 768px) {
  .mt-hide-desktop {
    display: none !important;
  }
}
@media (prefers-color-scheme: dark) {
  .mt-hide-dark {
    display: none !important;
  }
}
@media (prefers-color-scheme: light) {
  .mt-hide-light {
    display: none !important;
  }
}
        """.trimIndent()
}
