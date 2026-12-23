# The Evolution of Complexity

*Build the world, atom by atom.*

[![The Evolution of Complexity: title screen](docs/UI.png)](https://maratmingazov.github.io/carsonella/)

### [▶ Play in your browser](https://maratmingazov.github.io/carsonella/)

![Building a water molecule: hydrogen atoms are dragged onto oxygen, and a card about water opens](docs/demo.gif)

Everything around us is made of a few simple things. Particles become atoms, atoms become molecules,
and somehow molecules become life. I find that amazing, so I'm making this game to explore how it
happens, one atom at a time.

Right now you have four elements: hydrogen, carbon, nitrogen and oxygen. Drag them onto the field,
let them bond, and see which molecules you can build.

The project is free and non-commercial, with no ads and nothing to buy. I make it to learn, and to
share what I learn.

If you enjoy it, you can support me with a ⭐ on this repository
or [buy me a coffee ☕](https://ko-fi.com/maratmingazov). It would make me really happy!

## How it's made

The whole game is written in Kotlin with
[Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/) and runs in the browser on
Kotlin/Wasm. There is no game engine and no physics library: atoms, bonds and hand-drawn buttons are
all drawn with Compose.

- **`shared`** is the chemistry and physics: atoms, molecules, forces, bond energies and reaction
  rules. Plain Kotlin that knows nothing about the UI.
- **`composeApp`** is the game: the world that ticks about 60 times a second, the renderer and the
  screens. The UI is the same code on every platform.

Bonds aren't scripted. Atoms connect when they get close and have free valence. Every molecule is a
graph, and when a new one forms, the game looks its graph up in a registry of known molecules. That's
how it knows you've just made water.

To run it yourself:

```sh
./gradlew :composeApp:wasmJsBrowserDevelopmentRun   # in the browser
./gradlew :composeApp:run                           # on desktop
```

---

*Inspired by [The Evolution of Trust](https://ncase.me/trust/) by Nicky Case.*
