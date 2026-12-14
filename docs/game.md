# Sample game design

## REQ-01 Initial scene

The first playable frame is entirely opaque black. There is no HUD, audio,
input binding or simulation yet. The operating system controls exit.
Desktop covers the primary display at its current mode. Android fills the
activity window, hides system bars and resumes after backgrounding.
The game never requests a video mode switch.

## Starting a new game

Replace REQ-01 with the desired scene and its observable acceptance checks.
Record controls, update rules, save format and asset ownership here as needed.
Keep undecided items marked TO BE DEFINED. Document consequential choices
with alternatives and test evidence in docs/decisions/.
