# CCTV Academy Native UI — Design System

This document records the visual foundation introduced in the native prototype. It is intentionally limited to the home, chapter-list, and lesson-reading patterns; it does not define a redesign of every screen.

## Visual identity

- Primary: deep forest green `#123C3A`
- Accent: restrained teal `#168C83`
- Secondary accent: warm amber `#B36B32`, reserved for emphasis
- Light canvas: `#F5F7F4`; content surface: `#FFFFFF`
- Dark canvas: `#101A19`; content surface: `#192624`
- Main text: `#172321`; secondary text: `#65736F`
- Semantic error/success/warning colors remain separate from brand colors.

## Shape and spacing

- Compact controls: 8–12 dp corners
- Standard surfaces: 18 dp corners
- Featured surfaces: 24 dp corners
- Main screen gutter: 18 dp
- Section rhythm: 14–18 dp
- Touch controls retain Material 3 minimum interaction sizing.

## Typography

Persian-first sans-serif system typography with a consistent scale:
- Headlines: 21–30 sp, bold, generous line height
- Titles: 14–19 sp, semibold
- Body: 14–16 sp, 25–29 sp line height for long-form reading
- Labels: 11–13 sp, medium/semibold

## Reusable patterns

- `AcademyMetric`: compact learning summary; not a repeated dashboard card.
- `AcademyQuickAction`: a small, direct entry point to an existing section.
- Chapter rows: number, title, sample-topic count, and progress from existing Room topic records.
- Lesson header: breadcrumb, title, and persisted visit indication.
- Existing SVGs, diagrams, exercises, simulators, and offline image placeholders are retained.

## Behavior and constraints

- Light and dark themes share the same semantic roles.
- RTL remains provided at the application root.
- No WebView, external image loading, downloaded media, animation, or new media dependency is introduced.
- Quiz, practice, simulator, navigation route, and persistence write behavior remain unchanged. The only persistence API addition reads existing topic progress and most-recent visited topic rows; it does not add a table or change stored data.
- The prototype still contains only its existing sample topics. The UI labels progress as sample-topic progress to avoid implying that all academy content has migrated.
