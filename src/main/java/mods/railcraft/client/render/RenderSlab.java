/*
 * Copyright (c) CovertJaguar, 2014 http://railcraft.info This code is the property of CovertJaguar and may only be used
 * with explicit written permission unless otherwise specified on the license page at
 * http://railcraft.info/wiki/info:license.
 */
package mods.railcraft.client.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;

import mods.railcraft.common.blocks.aesthetics.EnumBlockMaterial;
import mods.railcraft.common.blocks.aesthetics.slab.BlockRailcraftSlab;
import mods.railcraft.common.blocks.aesthetics.slab.TileSlab;

/**
 *
 * @author CovertJaguar <http://www.railcraft.info>
 */
public class RenderSlab extends BlockRenderer {

    public RenderSlab() {
        super(BlockRailcraftSlab.getBlock());
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
            RenderBlocks renderBlocks) {
        boolean rendered = false;
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileSlab) {
            TileSlab slab = (TileSlab) tile;
            EnumBlockMaterial top = slab.getTopSlab();
            EnumBlockMaterial bottom = slab.getBottomSlab();
            if (top != null && top == bottom) {
                if (canRenderInPass(renderBlocks, top)) {
                    renderSlab(renderBlocks, block, x, y, z, top, 0.0F, 1.0F);
                    rendered = true;
                }
            } else {
                if (top != null && canRenderInPass(renderBlocks, top)) {
                    renderSlab(renderBlocks, block, x, y, z, top, 0.5F, 1.0F);
                    rendered = true;
                }
                if (bottom != null && canRenderInPass(renderBlocks, bottom)) {
                    renderSlab(renderBlocks, block, x, y, z, bottom, 0.0F, 0.5F);
                    rendered = true;
                }
            }
        }
        return rendered;
    }

    private void renderSlab(RenderBlocks renderer, Block block, int x, int y, int z, EnumBlockMaterial material,
            float minY, float maxY) {
        EnumBlockMaterial previous = BlockRailcraftSlab.TEXTURE_SLAB.get();
        BlockRailcraftSlab.TEXTURE_SLAB.set(material);
        try {
            renderer.setRenderBounds(0.0F, minY, 0.0F, 1.0F, maxY, 1.0F);
            renderer.renderStandardBlock(block, x, y, z);
        } finally {
            if (previous == null) BlockRailcraftSlab.TEXTURE_SLAB.remove();
            else BlockRailcraftSlab.TEXTURE_SLAB.set(previous);
        }
    }

    private boolean canRenderInPass(RenderBlocks renderer, EnumBlockMaterial slab) {
        int pass = BlockRailcraftSlab.currentRenderPass;
        return renderer.hasOverrideBlockTexture() || ((pass == 1) == (slab.isTransparent()));
    }

    @Override
    public void renderItem(RenderBlocks renderBlocks, ItemStack item, ItemRenderType renderType) {
        Block block = getBlock();
        int meta = item.getItemDamage();
        RenderTools.renderBlockOnInventory(renderBlocks, block, meta, 1);
    }
}
