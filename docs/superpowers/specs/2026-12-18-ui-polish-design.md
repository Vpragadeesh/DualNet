# UI polish — short design

## Intent
Make DualNet's existing screens easier to read and interact with without
changing where users find controls.

## Goals and constraints
- Keep every button and navigation control in its existing position, order,
  parent and size; preserve the existing screen layout.
- Retain the dark, AMOLED and light themes and the teal/amber identity.
- Improve visual hierarchy, contrast, focus and pressed/selected feedback.
- Make clear that torrent transport splits are estimates, not verified
  physical network usage; leave the aggregate speed and download behavior intact.
- Preserve existing work and downloaded data; add no dependencies.

## Approaches
- **Polish the existing UI (chosen):** refine existing theme tokens, drawables,
  accessibility semantics and text, without rearranging controls.
- **Bolder visual refresh:** more visual change, but greater risk to the
  familiar layout and existing button positions.

## Scope and verification
Update only the affected Android UI resources and presentation code. Do not
change the download engine, networking, session handling or button actions.
Verify existing button layout attributes and ordering, relevant accessibility
and contrast, and the project's unit tests, lint and debug build. Do not
install over the user's app or disturb downloads without permission.
