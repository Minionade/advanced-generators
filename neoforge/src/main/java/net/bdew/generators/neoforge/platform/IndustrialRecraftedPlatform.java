package net.bdew.generators.neoforge.platform;

import com.portingdeadmods.indrec.IRCapabilities;
import com.portingdeadmods.indrec.api.blockentities.GeneratorBlockEntity;
import com.portingdeadmods.indrec.api.energy.EnergyHandler;
import com.portingdeadmods.indrec.api.energy.EnergyTier;
import com.portingdeadmods.indrec.registries.IREnergyTiers;
import net.bdew.generators.config.GeneratorConfig;
import net.bdew.generators.machine.MachineBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.function.Supplier;

/**
 * Industrial Recrafted: an EU output module behaves like one of its generators. Its machines and cables are passive,
 * so the module hands its energy to {@link GeneratorBlockEntity#transportEnergy}, the same call the mod's own
 * generators use. Isolates Industrial Recrafted classes from installs without it.
 */
final class IndustrialRecraftedPlatform {
    private IndustrialRecraftedPlatform() {}

    /** The tier's own name in the mod's registry: the module tiers LV to IV are its low to insane. */
    private static Supplier<?> tierSupplier(MachineBlockEntity module) {
        return switch (module.kind()) {
            case EU_OUTPUT_LV -> IREnergyTiers.LOW;
            case EU_OUTPUT_MV -> IREnergyTiers.MEDIUM;
            case EU_OUTPUT_HV -> IREnergyTiers.HIGH;
            case EU_OUTPUT_EV -> IREnergyTiers.EXTREME;
            default -> IREnergyTiers.INSANE;
        };
    }

    /**
     * Industrial Recrafted's cables only treat a neighbour as an energy source if it offers its energy capability,
     * and they decide that when the cable is placed or updated, often before the machine has found its controller.
     * So the capability exists whenever this is an EU output looking at that side; what it holds follows the
     * controller's current state.
     */
    static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<MachineBlockEntity> type) {
        event.registerBlockEntity(IRCapabilities.ENERGY_BLOCK, type, (module, side) -> {
            if (side == null || !module.kind().isEuOutput()) return null;
            // Industrial Recrafted asks with the direction that points from the asker into this block, not with the
            // face being touched as NeoForge does: a cable south of an output facing south asks with north.
            Direction face = module.getBlockState().getValue(BlockStateProperties.FACING);
            if (side.getOpposite() != face) return null;
            return new ModuleEnergy(module, face, tier(module));
        });
    }

    @SuppressWarnings("unchecked")
    private static EnergyTier tier(MachineBlockEntity module) {
        // Cast through the interface: the tier classes moved between versions of the mod
        return ((Supplier<? extends EnergyTier>) tierSupplier(module)).get();
    }

    static void push(MachineBlockEntity module) {
        var level = module.getLevel();
        if (level == null || module.controller() == null || !module.kind().isEuOutput()) return;
        Direction side = module.getBlockState().getValue(BlockStateProperties.FACING);
        if (!module.outputEnabled(side)) return;
        var energy = new ModuleEnergy(module, side, tier(module));
        GeneratorBlockEntity.transportEnergy(level, module.getBlockPos(), energy);
        pushToNeighbour(level, module, side, energy);
    }

    /**
     * Industrial Recrafted machines also take energy straight from a neighbouring source (its generators do that
     * to adjacent machines), so a machine touching the output works without a cable. Counts against the tier's rate.
     */
    private static void pushToNeighbour(Level level, MachineBlockEntity module, Direction side, ModuleEnergy energy) {
        // the same direction convention as above: from this block towards the neighbour
        EnergyHandler target = level.getCapability(IRCapabilities.ENERGY_BLOCK, module.getBlockPos().relative(side), side);
        // never hand a machine a higher tier than it was built for: it would burn out
        if (target == null || !target.canFillEnergy() || target.getEnergyTier().order() < energy.getEnergyTier().order()) return;
        int room = Math.max(0, energy.getEnergyTier().maxOutput() - energy.drained);
        int offered = Math.min(room, energy.getEnergyStored());
        if (offered <= 0) return;
        int accepted = target.fillEnergy(offered, true);
        if (accepted <= 0) return;
        accepted = energy.drainEnergy(accepted, false);
        if (accepted > 0) target.fillEnergy(accepted, false);
    }

    /** What the machine's energy looks like to Industrial Recrafted, in EU. */
    private static final class ModuleEnergy implements EnergyHandler {
        private final MachineBlockEntity module;
        private final Direction side;
        private final EnergyTier tier;

        ModuleEnergy(MachineBlockEntity module, Direction side, EnergyTier tier) {
            this.module = module; this.side = side; this.tier = tier;
        }

        private int toEu(long fe) { return (int) Math.min(Integer.MAX_VALUE, Math.max(0, fe) / GeneratorConfig.fePerEu()); }

        /** What this face may give: what the controller has, within the face's limit, when output is on. */
        @Override public int getEnergyStored() {
            var core = module.controller();
            if (core == null || !module.outputEnabled(side)) return 0;
            return toEu(Math.min(core.energy, core.outputLimit(module, side)));
        }
        @Override public int getEnergyCapacity() { var core = module.controller(); return core == null ? 0 : toEu(core.energyCapacity); }
        @Override public EnergyTier getEnergyTier() { return tier; }
        @Override public boolean canDrainEnergy() { return true; }
        @Override public boolean canFillEnergy() { return false; }
        @Override public void setEnergyStored(int energy) {}
        @Override public void setEnergyCapacity(int capacity) {}

        /** EU taken so far this tick. */
        int drained;

        @Override public int drainEnergy(int amount, boolean simulate) {
            var core = module.controller();
            int eu = Math.min(Math.max(0, amount), getEnergyStored());
            if (core == null || eu <= 0) return 0;
            if (!simulate) {
                core.extractEnergy((long) Math.ceil(eu * GeneratorConfig.fePerEu()), false);
                core.recordOutput(module, side, eu);
                drained += eu;
            }
            return eu;
        }
    }
}
