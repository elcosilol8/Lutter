# Decisions 2026-12-31 (Jessica)

- Idea 16 first: synchronized code is the surface; the project's own
  SweetEditor library will implement `CodeEditorSurface` in `core/ui`.
  Editor integration is paused until that library is ready; interfaces
  are prepared now. No third-party editor wrapper code is used.
- Only Compose generated code today; future frameworks reuse the surface.
- Structure: `androidApp` and `desktopApp` hosts at the top, shared
  editor in `shared`. No `apps` folder, so hosts are not confused with
  a third target.
- Redesign later; lanes 4 (theme) and 5 (resources) continue in
  parallel; autocomplete out of scope until the library is included.
- Package waits to be passed all together; no registry number is
  closed by this branch.
