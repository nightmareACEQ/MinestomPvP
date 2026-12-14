# Module catalog

PvPClient registers **82 modules**. Every module inherits an individual persisted keybind; named features additionally register their own settings. Entries marked as telemetry/awareness are read-only observations; they do not simulate server state. The full module source is in `src/main/java/com/pvpclient/`.

## Combat

- **AutoCrit** — Automates critical hits (jump / packet / hybrid).
- **CritInfo** — Critical-hit readiness indicator.
- **AttackCooldown** — Attack cooldown awareness and timing gate.
- **ComboAssist** — Combo counter, timer and milestones.
- **HitTiming** — Hit timing and miss-rate analysis.
- **TargetSelect** — Target selection with range/FOV/LOS filters.
- **WeaponSelect** — Automatic best-weapon selection.
- **SwordAnalysis** — Sword damage, speed, DPS and enchantments.
- **AutoShieldDisable** — Switches to an axe to disable blocking shields.
- **ShieldStatus** — Target shield blocking/disable detection.
- **AxeTiming** — Axe cooldown and shield-disable window timing.
- **ShieldAnalysis** — Shield facing, block uptime and counters.
- **WeaponSwitch** — Keybind weapon switching (sword/axe/mace/shield).
- **CooldownTrack** — Attack cooldown tracking and timing.
- **ShieldIndicator** — Shield disable state indicator.
- **EquipmentAwareness** — Target armor, durability and enchantments.
- **AutoStunweb** — Places a cobweb at the target's feet to stun them.
- **StunwebTiming** — Stunweb placement timing prediction.
- **CobwebAssist** — Best cobweb placement block assistance.
- **CobwebDetect** — Detects trapped targets and counts traps.
- **CobwebInventory** — Cobweb count and hotbar refill awareness.
- **StunwebAnalysis** — Stunweb attempts, successes and success rate.
- **CobwebVisualize** — Nearby cobwebs and trap visualization.
- **WindChargeAware** — Wind-charge inventory and launch awareness.
- **WindChargeTiming** — Target velocity and wind-charge timing cues.
- **LaunchAnalysis** — Three-axis launch velocity analysis.
- **WindChargeInventory** — Wind-charge total and hotbar inventory.
- **StunSlam** — Axe stun window and fall-distance cueing.
- **StunSlamTiming** — Stun-slam timing window and target range.
- **StunSlamAnalysis** — Stun-slam session attempt and success telemetry.
- **WindChargeIndicators** — Compact wind-charge and fall indicators.
- **MaceMechanics** — Mace enchantments and equipment mechanics.
- **FallDistance** — Local fall distance and critical-hit context.
- **MaceCrit** — Mace-held fall distance cue.
- **SmashInfo** — Mace smash context and Density level.
- **DamageCalc** — Vanilla-derived held-weapon melee damage estimate.
- **MaceEquipment** — Mace inventory and enchantment awareness.
- **MaceTraining** — Mace practice session performance metrics.
- **MaceIndicators** — Compact mace and fall-distance display.
- **PearlAssist** — Ender pearl stock and target distance cues.
- **PotionAssist** — Active effect count and health context.
- **KnockbackInfo** — Target velocity readout for knockback analysis.
- **ArmorInfo** — Armor points and toughness readout.
- **ProjectileInfo** — Pearl and wind-charge stock information.
- **TargetMovement** — Target speed and horizontal movement vector.
- **Positioning** — Target range and relative elevation.
- **WeaponAttributes** — Attack-damage attribute and held weapon details.
- **ReachInspector** — Observed target distance without changing reach.
- **AttributeInspect** — Attack and armor-related attribute inspector.
- **RangeInfo** — Target range compared with configured scan range.

## Movement

- **AutoSprint** — Automatically maintains sprint when eligible.
- **SprintStatus** — Sprint state and forward-input status.
- **WTapping** — Manual W-tap input and sprint coaching.
- **STapping** — Manual S-tap input and movement coaching.
- **SprintReset** — Observed sprint transition count and recency.
- **SpeedDisplay** — Horizontal movement speed in blocks per tick.
- **JumpInfo** — Grounded state and vertical velocity.
- **MovementStats** — Sprint, horizontal speed and vertical movement telemetry.

## Render

- **TargetHud** — Compact target health, armor, distance and status panel.
- **CustomCrosshair** — Custom crosshair shape, size and color.
- **PotionTimer** — Compact timer HUD for active potion effects.
- **ModuleIndicators** — Enabled-module indicator HUD visibility and scale.
- **CombatIndicators** — Combat status and telemetry HUD indicator settings.
- **ThemeColors** — Edit primary and secondary GUI accent colors.
- **HudEditor** — Open live HUD positioning and scaling editor.
- **GuiScale** — Overlay GUI scale multiplier.

## Player

- **PlayerInfo** — Local health, absorption and armor summary.
- **TargetInfo** — Current target identification and health information.
- **PotionWarnings** — Per-effect potion expiration warnings.
- **InventoryAwareness** — Inventory capacity and selected-item awareness.
- **CombatStatus** — Current tracked combat state and combo telemetry.
- **EquipmentInfo** — Armor-piece count, durability and offhand information.
- **PlayerStats** — Session hit, miss, accuracy and combo statistics.
- **EffectTracker** — Active effect count and remaining-time summary.

## Misc

- **ConfigManager** — Save, export and inspect client profile data.
- **ThemeManager** — Select a built-in dark GUI theme.
- **KeybindManager** — Audit and manage module keybinds in the ClickGUI.
- **ModuleSearch** — Search registered module names and descriptions.
- **ProfileManager** — Switch between saved client configuration profiles.
- **Notifications** — Subtle stacked notifications with optional sounds.
- **DebugInfo** — Compact diagnostics for client and module state.
- **PerformanceStats** — Client FPS and JVM memory diagnostics.

## Behavior notes

- Modules that report timing, hit results, armor, target movement, effects, or reach are client-observed and can differ from the server-authoritative state.
- `AutoSprint` changes local sprint state while vanilla eligibility conditions hold. `AutoStunweb` attempts ordinary block interaction and can be rejected by reach, visibility, inventory, server rules, or anti-cheat.
- The client does not implement packet-based reach modification, hidden entity data, or live server/API scraping.
- Some adjacent modules intentionally share telemetry foundations; their category-specific measurements and settings remain independently persisted. See `docs/LIMITATIONS.md` for the compile/runtime verification boundary.
