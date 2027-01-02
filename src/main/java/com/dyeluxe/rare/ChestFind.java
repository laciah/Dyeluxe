package com.dyeluxe.rare;

public record ChestFind<Kind extends RareDrop>(Kind drop, DropTitle title) {}
