# 2D Ecosystem & Wildfire Simulator

[![Tests](https://github.com/RuiPatinha/2D-ecosystem-wildfire-simulation/actions/workflows/tests.yml/badge.svg)](https://github.com/RuiPatinha/2D-ecosystem-wildfire-simulation/actions/workflows/tests.yml)

A small living world in Java and JavaFX. Rabbits graze, foxes hunt them, and wildfires
sweep through the forests with the wind. Nobody controls the animals: the population
rises and falls because of a few simple rules.

![Two wildfires spreading through the forest while rabbits and foxes run away](docs/screenshot.png)

## Play it on Windows

1. Download the zip from the [latest release](https://github.com/RuiPatinha/2D-ecosystem-wildfire-simulation/releases/latest).
2. Right-click it and choose **Extract All**.
3. Open `EcosystemWildfireSimulator.exe`. You don't need to install Java.

Windows may show a blue "Windows protected your PC" message, because the program isn't signed
with a paid certificate. Choose **More info**, then **Run anyway**, or run it from the code instead.

## Run it from the code

You need Java 26. Maven is downloaded for you.

```
git clone https://github.com/RuiPatinha/2D-ecosystem-wildfire-simulation.git
cd 2D-ecosystem-wildfire-simulation
./mvnw javafx:run
```

On Windows, use `.\mvnw.cmd javafx:run`. To run the tests, use `./mvnw test`.
To build the Windows version, use `.\packaging\build-windows.ps1 0.7.0`.

## Controls

| Key | Action |
| --- | --- |
| Click on the map | Start a fire there |
| `F` | Start a fire in a random place |
| `W` | Change the wind |
| `+` / `-` | Faster / slower |
| `Space` | Pause |
| `N` | New world |

## The rules

**Fire** spreads to the four neighbouring cells. It has an 80% chance to spread with the wind,
20% against it and 50% to the sides. Trees catch fire less easily than grass but burn three times
as long. Rocks and bare ground stop it.

**Plants** grow back: grass that was eaten first, burned grass later and burned trees last.

**Rabbits** eat grass, run from foxes and are hidden from them among the trees. Two well-fed
rabbits near each other can have a baby, unless the area is already crowded.

**Foxes** hunt when they are hungry. They move twice as fast as rabbits, but a catch only
works 40% of the time.

All animals run from fire, starve without food and die of old age. If a species disappears,
a few new animals eventually arrive from the edge of the map.

## How the code is organised

| Package | What it does |
| --- | --- |
| `World` | The grid, how the map is generated and how plants grow back |
| `Fire` | How fire spreads and burns out |
| `Environment` | Wind and weather |
| `Animals` | What all animals share, plus the rabbit and the fox |
| `Simulation` | Puts everything together, one tick at a time |
| `Ui` | The JavaFX window and the drawing |

The simulation knows nothing about the window, so the tests can run thousands of ticks without
opening one. The random numbers come from a single source, so the same seed always gives the
same story.

## Versions

- [x] 0.1 to 0.4: the grid, fire and wind
- [x] 0.5: forests that burn longer and grow back
- [x] 0.6: rabbits
- [x] 0.7: foxes
- [ ] 0.8: eagles
- [ ] 0.9: weather and ecosystem statistics
- [ ] 1.0: save and load, and a polished interface

## Artwork

The animals and trees come from a third-party asset pack, which belongs to its author.
