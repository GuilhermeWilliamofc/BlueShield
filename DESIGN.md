---
name: BlueShield - Nocturnal Eye Care & Blue Light Filter
platform: Android Mobile (Jetpack Compose)
colors:
  surface: '#0f0b3c'
  surface-dim: '#0f0b3c'
  surface-bright: '#363364'
  surface-container-lowest: '#0a0538'
  surface-container-low: '#181445'
  surface-container: '#1c1949'
  surface-container-high: '#262454'
  surface-container-highest: '#312f5f'
  on-surface: '#e3dfff'
  on-surface-variant: '#d8c3ad'
  inverse-surface: '#e3dfff'
  inverse-on-surface: '#2d2a5b'
  outline: '#a08e7a'
  outline-variant: '#534434'
  surface-tint: '#ffb95f'
  primary: '#ffc174'
  on-primary: '#472a00'
  primary-container: '#f59e0b'
  on-primary-container: '#613b00'
  inverse-primary: '#855300'
  secondary: '#4edea3'
  on-secondary: '#003824'
  secondary-container: '#00a572'
  on-secondary-container: '#00311f'
  tertiary: '#f5c80c'
  on-tertiary: '#3c2f00'
  tertiary-container: '#d5ad00'
  on-tertiary-container: '#534200'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#ffddb8'
  primary-fixed-dim: '#ffb95f'
  on-primary-fixed: '#2a1700'
  on-primary-fixed-variant: '#653e00'
  secondary-fixed: '#6ffbbe'
  secondary-fixed-dim: '#4edea3'
  on-secondary-fixed: '#002113'
  on-secondary-fixed-variant: '#005236'
  tertiary-fixed: '#ffe083'
  tertiary-fixed-dim: '#eec200'
  on-tertiary-fixed: '#231b00'
  on-tertiary-fixed-variant: '#574500'
  background: '#0f0b3c'
  on-background: '#e3dfff'
  surface-variant: '#312f5f'
typography:
  display-lg:
    fontFamily: Nunito Sans
    fontSize: 40sp
    fontWeight: '900'
    lineHeight: 48sp
  display-lg-mobile:
    fontFamily: Nunito Sans
    fontSize: 32sp
    fontWeight: '900'
    lineHeight: 40sp
  headline-xl:
    fontFamily: Nunito Sans
    fontSize: 28sp
    fontWeight: '800'
    lineHeight: 36sp
  headline-lg:
    fontFamily: Nunito Sans
    fontSize: 24sp
    fontWeight: '800'
    lineHeight: 32sp
  headline-md:
    fontFamily: Nunito Sans
    fontSize: 20sp
    fontWeight: '700'
    lineHeight: 28sp
  body-lg:
    fontFamily: Nunito Sans
    fontSize: 18sp
    fontWeight: '600'
    lineHeight: 26sp
  body-md:
    fontFamily: Nunito Sans
    fontSize: 16sp
    fontWeight: '600'
    lineHeight: 24sp
  body-sm:
    fontFamily: Nunito Sans
    fontSize: 14sp
    fontWeight: '600'
    lineHeight: 20sp
  label-lg:
    fontFamily: Nunito Sans
    fontSize: 16sp
    fontWeight: '800'
    lineHeight: 20sp
  label-md:
    fontFamily: Nunito Sans
    fontSize: 13sp
    fontWeight: '800'
    lineHeight: 16sp
  label-sm:
    fontFamily: Nunito Sans
    fontSize: 11sp
    fontWeight: '800'
    lineHeight: 14sp
rounded:
  sm: 8dp
  DEFAULT: 16dp
  md: 20dp
  lg: 24dp
  xl: 32dp
  full: 9999dp
spacing:
  gutter: 16dp
  margin: 24dp
  space-xs: 4dp
  space-sm: 8dp
  space-md: 16dp
  space-lg: 24dp
  space-xl: 32dp
icons:
  style: Material Symbols Outlined
  size: 24dp
  fill: 0 (outlined)
  weight: 400
  grade: 0
  optical-size: 24
---

## Direction

**Concept**: Nocturnal eye wellness companion with gamified tactile interface inspired by bedtime ritual objects — soft night lights, smooth sleep masks, chunky bedside clock buttons.

**Visual Posture**: Tactile Gamified Nocturnal. Deep midnight indigo surfaces with warm ember accents. 3D push-button geometry balanced with soothing nightscape aesthetics.

**Leading Device**: Structural with chunky 3D interactive elements that provide immediate tactile feedback.

**Qualities**: Protective, encouraging, playfully disciplined, bio-rhythm aware
**Anti-qualities**: Clinical, punitive, sterile, harsh

**Motion Character**: Satisfying mechanical responses with gentle spring physics. Tempo is deliberate and calming — nothing snaps or jarrs. Controls compress and spring back like soft rubber buttons. Overlays grow from their triggers with gentle easing.

**Signature Details**:
- 3D chunky toggle switches with tactile travel animation
- Warm gradient progress bars mimicking ember glow
- Material Icons with subtle fill transitions on state change

## Brand & Style

This design system translates the high-engagement, gamified tactile language of learning apps into a soothing, nocturnal eye-wellness experience. The personality is encouraging, protective, playfully disciplined, and bio-rhythm aware.

The aesthetic subverts traditional clinical ophthalmology interfaces by presenting blue light regulation, screen breaks, and circadian calibration as delight-driven micro-habits rather than punitive restrictions. The experience feels friendly and tangible, evoking the warm satisfaction of soft bedtime rituals.

## Colors

The palette protects scotopic vision while preserving playful chromatic vibrancy:

- **Primary (#ffc174 - Warm Ember)**: Melatonin protection and screen-warmth activation. Core action drives, primary CTA, and active filter states.
- **Secondary (#4edea3 - Mint Blink)**: Rested eyes, completed habits, 20-20-20 compliance, streak validation.
- **Tertiary (#f5c80c - Starlight Gold)**: Celebratory badges, flame/streak icons, experience milestones.
- **Surface Base (#0f0b3c - Deep Midnight)**: Saturated, low-photopic indigo preventing pupil strain in dark rooms.
- **Surface Elevation (#1c1949 to #312f5f)**: Card containers, dialog planes, inactive component slots with stepped hierarchy.

## Typography

Nunito Sans throughout for ultra-rounded terminals, generous x-height, and soft geometric warmth. Maintains maximum legibility through heavy optical filters and low screen brightness.

- **Display & Headlines**: Weights 800-900 (ExtraBold/Black) with tight tracking for cohesive, sticker-like text blocks.
- **Body Text**: Weight 600 (SemiBold) prevents thin stroke drop-off against deep backgrounds under aggressive dimming.
- **Labels**: Uppercase 800 (ExtraBold) with relaxed tracking for clear legibility on tactile button faces.

## Layout & Spacing

Mobile-first with single-thumb reachability. 8dp base grid. Vertical spacing between cards is generous (16-24dp) giving interactive objects physical separation like pieces on a board game.

## Navigation Structure

The app uses bottom navigation with 4 main screens:

1. **Filter** (home) - Main filter controls and presets
2. **Schedule** - Automatic scheduling configuration
3. **Sleep Tips** - Eye health tips and sleep advice
4. **Settings** - General app settings and advanced options

## Elevation & Depth

Visual depth uses physical "block extrusion" and tonal stepping, avoiding realistic shadows:

- **Chunky 3D Extrusion**: Interactive elements feature solid structural offsets. Buttons have thicker bottom rim that collapses when pressed, mimicking mechanical keyboard switches.
- **Card Shelving**: Non-interactive containers sit on elevated surfaces with subtle tonal shifts.

## Shapes

Hyper-rounded and squishy aesthetic. Buttons, badges, pills use full stadium contours (rounded-full or 16-32dp corners). Cards carry 16-20dp corners rejecting sharp clinical geometry.

## Components

### Bottom Navigation
- 4 items with icons and labels
- Selected state: secondary color with icon fill
- Unselected: on-surface-variant with outline icons
- Background: surface-container-high
- Height: 80dp with safe area insets

### Chunky Toggle Switches
- Extra-wide capsule track (64×36dp) in surface-container-highest
- Active: secondary-container track color
- Sliding thumb: inverse-surface disc with check icon when on
- Crisp bouncy spring animation

### Preset Cards
- 2×2 grid for main presets + full-width special preset
- Surface-container background (surface-container-high when selected)
- Include temperature value in tertiary color
- Primary color check badge when selected
- 16dp rounded corners

### Filter Control Sliders
- Custom track: surface-container-lowest with rounded-full shape
- Progress: gradient from primary-container to primary
- Stepper buttons: 44×44dp surface-container-high
- Value display: surface-container-highest pill badge
- Material Icons for plus/minus

### Cards
- Base: surface-container (16dp rounded)
- Elevated: surface-container-high (16dp rounded)
- Padding: 16dp standard, 20-24dp for important sections
- Spacing between cards: 16-24dp

## Motion Tokens

- **duration-instant**: 100ms (micro feedback)
- **duration-quick**: 200ms (state changes)
- **duration-normal**: 300ms (page transitions)
- **duration-slow**: 400ms (overlays, modals)
- **easing-standard**: cubic-bezier(0.4, 0.0, 0.2, 1)
- **easing-decelerate**: cubic-bezier(0.0, 0.0, 0.2, 1)
- **easing-spring**: spring with damping 0.8, stiffness 400

## Icons

Material Symbols Outlined exclusively:
- Size: 24dp standard
- Fill: 0 for inactive, 1 for active/selected states
- Weight: 400
- Optical size: 24

Mapping:
- Filter/Shield: `shield_moon`
- Night mode: `bedtime`, `nightlight`
- Schedule: `schedule`, `routine`
- Brightness: `brightness_medium`
- Temperature: `thermostat`, `device_thermostat`
- Sleep tips: `psychology_alt`, `self_improvement`
- Settings: `settings`
- Warning: `warning`
- Add: `add`
- Remove: `remove`
- Check: `check`
- Close: `close`

## Accessibility

- Minimum touch target: 48×48dp
- Text contrast: 4.5:1 for body, 3:1 for large text
- Interactive contrast: 3:1 minimum for controls
- Focus indicators: 2dp outline in primary color
- Reduced motion: Replace spatial transforms with crossfades
- Screen reader: All icons have contentDescription
