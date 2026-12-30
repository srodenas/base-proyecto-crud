# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project context

Teaching project for a PMDM (Android multimedia/mobile programming) course: a single-module Android app in Kotlin that shows a CRUD list of rural hotels in a `RecyclerView`. The code is a step-by-step classroom example, so it is heavily commented in Spanish and each commit message explains the didactic step taken. Keep comments, UI strings and commit messages in Spanish, matching the existing style.

## Build and test

Gradle wrapper, single `:app` module, version catalog in `gradle/libs.versions.toml` (AGP 9.x, compileSdk 37, minSdk 24, Java 11, ViewBinding enabled, Glide for images, Navigation Component 2.9).

```bash
./gradlew assembleDebug                 # build the debug APK
./gradlew installDebug                  # install on a connected device/emulator
./gradlew lint                          # Android lint
./gradlew test                          # JVM unit tests (app/src/test)
./gradlew connectedAndroidTest          # instrumented tests (needs device)
./gradlew test --tests "com.example.proyectobaserecicler.ExampleUnitTest"   # single test class
```

Only the template example tests exist so far.

## Architecture

Clean architecture + MVVM (Views/ViewBinding, no Compose). Layers under `app/src/main/java/com/example/proyectobaserecicler/`; dependencies point inwards (`ui` → `domain` ← `data`):

- `domain/` – pure Kotlin. `models/Hotel` (immutable `data class`, no id), `models/ArgumentsHotel` (Bundle keys, incl. `ARGUMENT_POSITION`), `models/User` (no password on purpose), `interfaces/HotelRepository` and `interfaces/UserRepository` (repository contracts) and `usecases/` (`Get/Add/Update/DeleteHotelUseCase`, `Login/GetUser/LogoutUseCase`, one action each, called via `operator fun invoke`). CRUD is position-based.
- `data/` – `Repository` is an `object` holding the hard-coded seed list; `DaoHotels` is a singleton (private constructor + `companion object { val myDao by lazy { ... } }`) that owns the in-memory `MutableList` and always returns copies (`toList()`); `HotelRepositoryImpl` implements `HotelRepository` on top of `DaoHotels`. No hotel persistence: changes are lost when the app closes. `UserRepositoryImpl` combines `DaoUsers` (simulated server, one hard-coded user `santi@hoteles.com` / `1234`) and `SessionPreferences`.
- `ui/` – `MainActivity` is the app shell (Toolbar + Drawer + BottomNavigation around a `NavHostFragment`). Everything hotel-related lives in `ui/hoteles/`; `ui/creditos/`, `ui/fragmento1/`, `ui/fragmento2/` are simple screens (the last two are placeholders with a centered TextView); `ui/login/` is the login screen; `ui/dialog/DialogLogout` confirms logout.

Session (login is temporary fake data; the plan is to replace `DaoUsers` with an API via Retrofit):

- `LoginActivity` is the LAUNCHER; `MainActivity` is `exported="false"`. `LoginViewModel` exposes a `LoginState` sealed class (`CheckingSession`/`Form`/`Loading`/`LoggedIn`); an existing session skips the form.
- `data/SessionPreferences` is the only class that touches SharedPreferences (file `sesion`, excluded from backups in `res/xml/`). Never store the password. A session exists if there is a saved email.
- `MainActivity` never receives the user by `Intent`: `ui/viewmodel/MainViewModel` reads it from the repository. `DialogLogout` shares that VM (`activityViewModels`) and calls `logout()`; when `sessionClosed` is true `MainActivity` opens the login with `NEW_TASK | CLEAR_TASK`.
- `LogoutUseCase` clears the session and also calls `HotelRepository.resetHotels()` (provisional until the API exists).
- Factories that need a `Context` take `applicationContext`.

Navigation (Navigation Component + `NavigationUI`, no Safe Args):

- Layouts are split with `<include>` on purpose (the user asked for it): `activity_main.xml` (`DrawerLayout`, id `main`) → include `app_bar_layout_drawer.xml` (vertical LinearLayout: AppBarLayout/MaterialToolbar, include `content_ppal.xml` with the `NavHostFragment` `nav_host_fragment`, include `bottom_navigation.xml` whose root is the `BottomNavigationView`) + `NavigationView` (`nav_header.xml` + `menu/drawer_menu.xml`). Reach them via nested ViewBinding: `binding.appBarLayoutDrawer.toolbar`, `binding.appBarLayoutDrawer.bottomNavigation.root`; the header via `NavHeaderBinding.bind(navView.getHeaderView(0))`.
- `res/navigation/nav_graph.xml` (start: `hotelesFragment`). Menu item ids in `drawer_menu`, `bottom_menu` and `toolbar_menu` (overflow) are **the same ids as the destinations**, so `setupWithNavController` / `onNavDestinationSelected` navigate with no `when`. All four destinations are top-level in `AppBarConfiguration` (hamburger everywhere).
- Drawer: logout lives in its own `<group>` (that draws the divider) and is not a destination, so `MainActivity` replaces the NavigationView item listener to handle it and delegates the rest to `NavigationUI`. Back closes the open drawer via an `OnBackPressedCallback` toggled by a `DrawerListener` and re-synced in `onRestoreInstanceState` (a drawer restored open after rotation doesn't fire `onDrawerOpened`). The header shows the session user (`renderHeader`).
- Insets: the listener on `main` pads its two children (`appBarLayoutDrawer.root` and `navView`), not the `DrawerLayout` itself, which ignores its own padding when laying out children; it returns `CONSUMED` so BottomNavigationView/NavigationView don't add them again.

Coroutines (prepared for a future API): `HotelRepository`, use cases and `DaoHotels` are `suspend`. `DaoHotels` simulates latency with `delay(300)` and guards its list with a `Mutex`. Thread switching lives **only** in `HotelRepositoryImpl` (`withContext(Dispatchers.IO)`, "main-safe" convention); the ViewModel just uses `viewModelScope.launch` and sets LiveData with `.value` on Main — don't add `withContext` there. In each CRUD method the VM fetches the new list first and then sets `_hotelChange` and `_hotels` back-to-back (avoids an inconsistent notify if the view is recreated during the suspension).

Flow inside `ui/hoteles/`:

1. `viewmodel/HotelesViewModelFactory` wires dependencies by hand (DaoHotels → HotelRepositoryImpl → use cases → ViewModel); no Hilt.
2. `viewmodel/HotelesViewModel` holds UI state. Convention (keep it): private `MutableLiveData` named with `_` and a public read-only `LiveData` without it (`_hotels`/`hotels`, `_message`/`message`, `_hotelChange`/`hotelChange`). `hotelChange` is a `HotelChange` sealed class (`Inserted`/`Updated`/`Removed` + position) telling the view which `notifyItem...` to fire, since the VM must not touch the adapter. It is set **before** publishing the new list. `message` and `hotelChange` are one-shot: the view consumes them and calls `onMessageShown()` / `onHotelChangeDone()` to reset to `null`.
3. `views/HotelesFragment` gets the VM with `by viewModels { HotelesViewModelFactory() }` and observes with `viewLifecycleOwner`. The `hotels` observer assigns `adapterHotel.listHotel`, reads `hotelChange.value` and fires the granular notify (edit = remove + insert at the same position; add/edit also `scrollToPositionWithOffset(pos, 20)`); `null` (initial load / rotation) → `notifyDataSetChanged()`. Dialogs are shown with `childFragmentManager`.
4. `adapter/AdapterHotel` is a plain `RecyclerView.Adapter` kept as close as possible to the original on purpose (the user rejected `ListAdapter`/`DiffUtil`): `var listHotel: MutableList<Hotel>` plus delete/update lambdas. `ViewHHotel` takes an `ItemHotelBinding`, renders with Glide and checks `bindingAdapterPosition != NO_POSITION` before invoking the `(Int) -> Unit` callbacks.
5. `views/dialog/` `DialogFragment`s have empty constructors, receive data via `newInstance(...)` + `Bundle`, and share the Fragment's ViewModel with `viewModels(ownerProducer = { requireParentFragment() }, ...)`, calling it directly. New and Edit reuse `dialog_new_hotel.xml`; empty-field validation (Toast) stays in the dialogs.
