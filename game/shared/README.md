# Shared Core Sources

Use a separate core-specific source file for substantial loader/version API differences (such as Forge 1.16 player handling) rather than over-branching shared templates, and keep each relative class path unique per core.
