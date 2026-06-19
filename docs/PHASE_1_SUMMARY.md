# Phase 1 Summary: Project Foundation

## Phase Goal

Establish a compiling Android application shell with the design system, Hilt entry points, and navigation structure needed by later finance features.

## What Was Implemented

- Gradle configuration for Compose, Material 3, Hilt, and Navigation Compose
- `SpendWiseApp` application class
- Hilt-enabled `MainActivity`
- Light and dark Material 3 themes
- Reusable buttons, fields, cards, state views, filters, dialogs, and navigation components
- Route definitions, bottom navigation, drawer navigation, top bar, and add-transaction FAB
- Placeholder destinations for the planned feature set
- Initial README and package structure

The placeholder screens were intentionally temporary and were replaced by real features in later phases.

## Android Concepts Demonstrated

- Compose application entry points
- Material 3 theming and reusable design-system components
- Navigation Compose route graphs
- Hilt application/activity setup
- State hoisting through values and callbacks
- Top-level versus detail/form destinations

## Data Flow

```text
MainActivity
   -> SpendWiseTheme
   -> SpendWiseRoot
   -> NavController / Scaffold
   -> selected route
   -> feature or placeholder composable
```

No persistence or business-data flow was introduced in this phase.

## Important Files

- `SpendWiseApp.kt`: Hilt-enabled application entry point
- `MainActivity.kt`: Compose host activity
- `core/designsystem/theme/Theme.kt`: application color scheme and theme selection
- `core/designsystem/component/*`: reusable Material 3 UI building blocks
- `core/navigation/SpendWiseRoute.kt`: route metadata and navigation items
- `core/navigation/SpendWiseNavHost.kt`: app scaffold and navigation graph

## Important Classes

- `SpendWiseApp`: initializes Hilt at application scope
- `MainActivity`: installs Compose content
- `SpendWiseRoute`: provides stable route definitions
- `SpendWiseRoot`: owns drawer, bottom bar, top bar, FAB, and nav host

## Interview Notes

**Why define routes centrally?**

It avoids scattered string literals, keeps labels/icons close to destinations, and makes top-level navigation behavior easier to inspect.

**Why build reusable components before feature screens?**

Shared controls establish visual consistency and reduce repeated Compose code as features are added.

## Learning Checklist

- [x] Understand the Compose activity entry point
- [x] Trace theme setup from `MainActivity`
- [x] Identify bottom-bar and drawer destinations
- [x] Explain why detail routes are not bottom navigation items
- [x] Find reusable design-system components

## Future Improvements

- Add adaptive navigation for larger screens
- Add screenshot tests for the design system
- Add stronger accessibility semantics to shared components
- Move route arguments to type-safe navigation APIs when appropriate
