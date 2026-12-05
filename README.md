# Lifesteal Simple
Lifesteal Simple, like it says in the title, is a server-sided Lifesteal mod. In terms of "simple," this mod does not have:
- Heart Crafting
- Reviving
- Custom heart texture (heart items use the nether star texture)
- Custom chat messages

Reviving and heart crafting will be added in later updates to eventually become a one-to-one replica of the real Lifesteal plugin.

## How to use
### Mod config
This mod does not and will not have a settings file or screen. It will work immediately upon being installed into the server. Players **do not** need to install this mod on their side.
### Obtaining hearts
Players can gain hearts in 2 ways:
1. Kill another player, or be an indirect cause of the players death. (Somebody dying in lava while in combat, dying to a splash potion of poison, dying to fall damage while in combat, etc.)
2. Withdraw hearts
   Players can use the ``/withdraw_hearts {amount}`` command to withdraw a certain amount of heart items from their permanent heart count. If ``permanent_hearts - withdraw_amount < 1``, the command will not work.
