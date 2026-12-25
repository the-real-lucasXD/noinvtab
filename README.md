# No Inventory Tab Cycling
In Minecraft Java 26.4 and above, Mojang introduced a new accessibility feature:
> ### Accessibility
> Gameplay screens, such as the Crafting Table, now support keyboard navigation and narration<br>
> - [Minecraft Java 26.4 Changelog](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-4#:~:text=Accessibility,navigation%20and%20narration)

This means that players can now cycle through inventories and gameplay screens (e.g. crafting tables, smithing table, etc.) by pressing `tab`, which breaks keybinds bound to the `tab` key (e.g. hotbar slots). This mod undoes the change, so pressing `tab` works the same as in Minecraft Java versions 26.3 and older.

## Experiencing issues?
This mod doesn't restore the original `tab` key behaviour using the Minecraft Java 26.3 source code; instead, it recreates the original behaviour by injecting custom code into the Minecraft Java 26.4 client-side source code. As such, oversights are possible, and it would be appreciated if they were reported in [issues](https://github.com/the-real-lucasXD/noinvtab/issues). Thanks!
