# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project context

Teaching project for a PMDM (Android multimedia/mobile programming) course: a single-module Android app in Kotlin that shows a CRUD list of rural hotels in a `RecyclerView`. The code is a step-by-step classroom example, so it is heavily commented in Spanish and each commit message explains the didactic step taken. Keep comments, UI strings and commit messages in Spanish, matching the existing style.

## Build and test

Gradle wrapper, single `:app` module, version catalog in `gradle/libs.versions.toml` (AGP 9.x, compileSdk 37, minSdk 24, Java 11, ViewBinding enabled, Glide for images).

```bash
./gradlew assembleDebug                 # build the debug APK
./gradlew installDebug                  # install on a connected device/emulator
./gradlew lint                          # Android lint
./gradlew test                          # JVM unit tests (app/src/test)
./gradlew connectedAndroidTest          # instrumented tests (needs device)
./gradlew test --tests "com.example.proyectobaserecicler.ExampleUnitTest"   # single test class
```

JVM unit tests live in `app/src/test` (no instrumented tests beyond the template yet):
- `fakes/FakeHotelRepository` implements `HotelRepository` with its own list (never test through the `DaoHotels` singleton: its state leaks between tests); `fakes/TestHotels` holds sample data; `fakes/MainDispatcherRule` swaps `Dispatchers.Main` for a `StandardTestDispatcher`.
- `domain/usecases/*Test` – one class per use case, inside `runTest`.
- `ui/hoteles/viewmodel/HotelesViewModelTest` – needs `InstantTaskExecutorRule` + `MainDispatcherRule`; call `advanceUntilIdle()` after creating the VM (the `init` load is queued) and after each action. Includes a test that `hotelChange` is already set when `hotels` emits (the order the Fragment relies on).

## Architecture

Clean architecture + MVVM (Views/ViewBinding, no Compose). Layers under `app/src/main/java/com/example/proyectobaserecicler/`; dependencies point inwards (`ui` → `domain` ← `data`):

- `domain/` – pure Kotlin. `models/Hotel` (immutable `data class`, no id), `models/ArgumentsHotel` (Bundle keys, incl. `ARGUMENT_POSITION`), `interfaces/HotelRepository` (repository contract) and `usecases/` (`Get/Add/Update/DeleteHotelUseCase`, one action each, called via `operator fun invoke`). CRUD is position-based.
- `data/` – `Repository` is an `object` holding the hard-coded seed list; `DaoHotels` is a singleton (private constructor + `companion object { val myDao by lazy { ... } }`) that owns the in-memory `MutableList` and always returns copies (`toList()`); `HotelRepositoryImpl` implements `HotelRepository` on top of `DaoHotels`. No persistence: changes are lost when the app closes.
- `ui/` – `MainActivity` only inflates `activity_main.xml`, which statically hosts `HotelesFragment` in a `FragmentContainerView`. Everything hotel-related lives in `ui/hoteles/`.

Coroutines (prepared for a future API): `HotelRepository`, use cases and `DaoHotels` are `suspend`. `DaoHotels` simulates latency with `delay(300)` and guards its list with a `Mutex`. Thread switching lives **only** in `HotelRepositoryImpl` (`withContext(Dispatchers.IO)`, "main-safe" convention); the ViewModel just uses `viewModelScope.launch` and sets LiveData with `.value` on Main — don't add `withContext` there. In each CRUD method the VM fetches the new list first and then sets `_hotelChange` and `_hotels` back-to-back (avoids an inconsistent notify if the view is recreated during the suspension).

Flow inside `ui/hoteles/`:

1. `viewmodel/HotelesViewModelFactory` wires dependencies by hand (DaoHotels → HotelRepositoryImpl → use cases → ViewModel); no Hilt.
2. `viewmodel/HotelesViewModel` holds UI state. Convention (keep it): private `MutableLiveData` named with `_` and a public read-only `LiveData` without it (`_hotels`/`hotels`, `_message`/`message`, `_hotelChange`/`hotelChange`). `hotelChange` is a `HotelChange` sealed class (`Inserted`/`Updated`/`Removed` + position) telling the view which `notifyItem...` to fire, since the VM must not touch the adapter. It is set **before** publishing the new list. `message` and `hotelChange` are one-shot: the view consumes them and calls `onMessageShown()` / `onHotelChangeDone()` to reset to `null`.
3. `views/HotelesFragment` gets the VM with `by viewModels { HotelesViewModelFactory() }` and observes with `viewLifecycleOwner`. The `hotels` observer assigns `adapterHotel.listHotel`, reads `hotelChange.value` and fires the granular notify (edit = remove + insert at the same position; add/edit also `scrollToPositionWithOffset(pos, 20)`); `null` (initial load / rotation) → `notifyDataSetChanged()`. Dialogs are shown with `childFragmentManager`.
4. `adapter/AdapterHotel` is a plain `RecyclerView.Adapter` kept as close as possible to the original on purpose (the user rejected `ListAdapter`/`DiffUtil`): `var listHotel: MutableList<Hotel>` plus delete/update lambdas. `ViewHHotel` takes an `ItemHotelBinding`, renders with Glide and checks `bindingAdapterPosition != NO_POSITION` before invoking the `(Int) -> Unit` callbacks.
5. `views/dialog/` `DialogFragment`s have empty constructors, receive data via `newInstance(...)` + `Bundle`, and share the Fragment's ViewModel with `viewModels(ownerProducer = { requireParentFragment() }, ...)`, calling it directly. New and Edit reuse `dialog_new_hotel.xml`; empty-field validation (Toast) stays in the dialogs.
