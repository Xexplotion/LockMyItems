
# LockMyItems
Have you ever wanted to be able to lock items in specific inventory spots via item components? With this mod you can!
## How to obtain locked items
Since locked items require data components, they are unable to be acquired in survival and require commands or per-configured items.
## Lock modes
- `slot`: Locks items to an exact inventory slot
- `hotbar`: Allows the item to be moved around in the hotbar.
- `inventory`: Allows the item to move within the player's inventory and offhand.
- `container`: Permits the item to travel freely inside a container but not leave it.
- `none`:  Explicitly prevents any locking.

Example: `/give @s minecraft:diamond[lockmyitems:lock_mode=slot]`

## Roadmap
- Client/server side indicators on where locked items can be moved to.
- Config.
- More versions.

## License
GNU Lesser General Public License v3.0