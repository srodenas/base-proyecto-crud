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

Only the template example tests exist so far.

## Architecture

Layers under `app/src/main/java/com/example/proyectobaserecicler/`:

- `domain/` – `Hotel` model (mutable POJO-style class), `ArgumentsHotel` (Bundle keys), and `InterfaceDao` (data-access contract).
- `data/` – `Repository` is an `object` holding the hard-coded seed list; `DaoHotels` implements `InterfaceDao` as a singleton via a private constructor plus `companion object { val myDao by lazy { ... } }`. There is no persistence: CRUD changes live only in the controller's in-memory list.
- `ui/` – `MainActivity` only inflates `activity_main.xml`, which statically hosts `HotelesFragment` in a `FragmentContainerView`. Everything hotel-related lives in `ui/hoteles/`.

Flow inside `ui/hoteles/`:

1. `HotelesFragment.onViewCreated` sets the `LinearLayoutManager` on the RecyclerView, then creates `Controller(this)` and calls `controller.setAdapter()`. The layout manager must be set **before** the Controller is built, because the Controller reads it back for `scrollToPositionWithOffset`.
2. `Controller` owns the `MutableList<Hotel>` (copied from `DaoHotels.myDao.getDataHotels()`), builds `AdapterHotel`, wires the add button, and handles add/edit/delete. It reaches views through `fragment.binding`, uses `fragment.requireContext()` for Toasts, and `fragment.parentFragmentManager` to show dialogs.
3. `AdapterHotel` / `ViewHHotel` receive delete/update callbacks as lambdas `(Int) -> Unit`; the ViewHolder takes an `ItemHotelBinding`, renders with Glide, and checks `bindingAdapterPosition != NO_POSITION` before invoking callbacks.
4. `views/dialog/` holds `DialogFragment`s (`DialogNewHotel`, `DialogEditHotel`, `DialogDeleteHotel`) that report results back to the Controller via constructor lambdas. New and Edit both reuse `dialog_new_hotel.xml`; Edit passes current values through a `Bundle` built with `ArgumentsHotel` keys.
5. After mutating the list, the Controller calls granular `notifyItemInserted/Removed` (edit = remove + insert at same position) rather than `notifyDataSetChanged`.

Gotcha: `AdapterHotel.kt`, `ViewHHotel.kt` and `DialogDeleteHotel.kt` declare packages (`com.santi.pmdm.virgen.hospedaje.adapter` / `.dialogues`) that don't match their directories. Kotlin allows this, so imports must use the declared package, not the folder path.
