/*
 * MIT License
 *
 * Copyright (c) 2025-present ekulxam
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package survivalblock.atmosphere.registrar.shared;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=26.2
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;
import survivalblock.atmosphere.registrar.Registrant;
import survivalblock.atmosphere.registrar.annotation.ConstructItem;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public interface IItemRegistrant extends IRegistrant<Item> {
    @ApiStatus.Experimental
    @SuppressWarnings("UnusedReturnValue")
    default <S extends Item.Properties> IItemRegistrant modifyDefaultSettings(UnaryOperator<S> defaultSettingsModifier) {
        UnaryOperator<S> original = this.getDefaultSettings();
        this.<S>setDefaultSettings(settings -> defaultSettingsModifier.apply(original.apply(settings)));
        return this;
    }

    @ApiStatus.Experimental
    @SuppressWarnings("UnusedReturnValue")
    default <S extends Item.Properties> IItemRegistrant setDefaultSettings(UnaryOperator<S> defaultSettingsModifier) {
        return this;
    }

    @ApiStatus.Experimental
    <S extends Item.Properties> UnaryOperator<S> getDefaultSettings();

    @Override
    default <U extends Item> U register(String name, U obj) {
        return IRegistrant.super.register(name, obj);
    }

    @Override
    default <U extends Item> U register(ResourceKey<Item> key, U obj) {
        return IRegistrant.super.register(key, obj);
    }

    //? if >=26.2
    @Deprecated(since = "Minecraft 26.2")
    default <T extends Item, S extends Item.Properties> T register(String name, Function<S, T> itemFunction, S settings) {
        return this.register(this.createKey(name), itemFunction, settings);
    }

    default <T extends Item, S extends Item.Properties> T register(ResourceKey<Item> key, Function<S, T> itemFunction, S settings) {
        T item = itemFunction.apply(/*? >=1.21.2 {*/(S)/*?}*/ this.getDefaultSettings().apply(settings) /*? >=1.21.2 {*/.setId(key) /*?}*/);
        return this.register(key, item);
    }

    //? if >=26.2
    @Deprecated(since = "Minecraft 26.2")
    default BlockItem register(Block block) {
        return this.register(block, new Item.Properties()/*? >=1.21.2 {*/.useBlockDescriptionPrefix()/*?}*/);
    }

    //? if >=26.2 {
    default BlockItem register(BlockItemId id, Block block) {
        return this.register(id, block, new Item.Properties().useBlockDescriptionPrefix());
    }
    //?}

    //? if >=26.2
    @Deprecated(since = "Minecraft 26.2")
    default <S extends Item.Properties> BlockItem register(Block block, S settings) {
        return register(block, settings1 -> new BlockItem(block, settings1), settings);
    }

    //? if >=26.2 {
    default <S extends Item.Properties> BlockItem register(BlockItemId id, Block block, S settings) {
        return this.register(id, settings1 -> new BlockItem(block, settings1), settings);
    }
    //?}

    //? if >=26.2
    @Deprecated(since = "Minecraft 26.2")
    default <T extends Item, S extends Item.Properties> T register(Block block, Function<S, T> itemFunction, S settings) {
        //~ if >=1.21.11 'location()' -> 'identifier()'
        T item = this.register(block.builtInRegistryHolder().key().identifier().getPath(), itemFunction, settings);
        if (item instanceof BlockItem blockItem) {
            blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
        }
        return item;
    }

    //? if >=26.2 {
    default <T extends Item, S extends Item.Properties> T register(BlockItemId id, Function<S, T> itemFunction, S settings) {
        T item = this.register(id.item(), itemFunction, settings);
        if (item instanceof BlockItem blockItem) {
            blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
        }
        return item;
    }
    //?}

    /**
     * Uses reflection to add {@link Item}s from {@linkplain Block}s (<26.2) or {@linkplain BlockItemId}s (>=26.2).
     * Note that this method requires the Blocks to all be registered.
     * @param clazz the class containing the {@linkplain Block}s (<26.2) or {@linkplain BlockItemId}s (>=26.2)
     * @param tryAllByDefault true to attempt registration, even if no annotation is present
     * @return all successfully registered items
     */
    default Map<? extends Block, ? extends Item> registerFromAnnotations(Class<?> clazz, boolean tryAllByDefault) {
        return this.registerFromAnnotations(clazz, tryAllByDefault, clazz.getDeclaredFields());
    }

    /**
     * Uses reflection to add {@link Item}s from {@linkplain Block}s (<26.2) or {@linkplain BlockItemId}s (>=26.2).
     * Note that this method requires the Blocks to all be registered.
     * @param clazz the class containing the {@linkplain Block}s (<26.2) or {@linkplain BlockItemId}s (>=26.2)
     * @param tryAllByDefault true to attempt registration, even if no annotation is present
     * @param fields the fields to try deriving items from
     * @return all successfully registered items
     */
    default Map<? extends Block, ? extends Item> registerFromAnnotations(Class<?> clazz, boolean tryAllByDefault, Field[] fields) {
        ImmutableMap.Builder<Block, Item> builder = ImmutableMap.builder();
        for (Field field : fields) {
            try {
                Class<? extends Item> blockItemClass;
                //? if >1.21.1
                boolean useBlockTranslation;
                //? if >=26.2
                boolean suppressIdWarnings;
                if (field.isAnnotationPresent(ConstructItem.class)) {
                    ConstructItem construct = field.getAnnotation(ConstructItem.class);
                    if (construct.exclude()) {
                        continue;
                    }
                    blockItemClass = construct.constructor();
                    //? if >1.21.1
                    useBlockTranslation = construct.useBlockTranslation();
                    //? if >=26.2
                    suppressIdWarnings = construct.suppressIdWarnings();
                } else if (tryAllByDefault) {
                    blockItemClass = BlockItem.class;
                    //? if >1.21.1
                    useBlockTranslation = true;
                    //? if >=26.2
                    suppressIdWarnings = false;
                } else {
                    continue;
                }

                Object obj = field.get(null);
                Block block;
                //? if >=26.2 {
                BlockItemId id;
                if (obj instanceof BlockItemId) {
                    id = (BlockItemId) obj;
                    block = BuiltInRegistries.BLOCK.getValue(id.block());

                    if (block == null) {
                        continue;
                    }
                } else if (obj instanceof Block) {
                    id = null;
                    block = (Block) obj;
                    if (!suppressIdWarnings) {
                        Registrant.LOGGER.warn("Item {} from block {} in class {} is being registered reflectively without a BlockItemId! This is a deprecated (since Minecraft 26.2) action and will likely not be possible in future versions of the game.", blockItemClass.getName(), block, clazz.getName());
                    }
                } else {
                    continue;
                }
                //?} else {
                /*if (!(obj instanceof Block)) {
                    continue;
                }
                block = (Block) obj;
                *///?}

                Item item = this.constructItem(/*? >1.21.1 {*/useBlockTranslation,/*?}*/ blockItemClass, block /*? >=26.2 {*/, id/*?}*/);

                builder.put(block, item);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
        return builder.build();
    }

    default Item constructItem(/*? >1.21.1 {*/boolean useBlockTranslation,/*?}*/ Class<? extends Item> blockItemClass, Block block/*? >=26.2 {*/, @Nullable BlockItemId id/*?}*/) throws NoSuchMethodException {
        Item.Properties settings = new Item.Properties();
        //? if >1.21.1 {
        if (useBlockTranslation) {
            settings.useBlockDescriptionPrefix();
        }
        //?}

        Constructor<? extends Item> constructor = blockItemClass.getConstructor(Block.class, Item.Properties.class);

        Function<Item.Properties, Item> creator = properties -> {
            try {
                return constructor.newInstance(block, properties);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        };

        Item item;
        //? if >=26.2 {
        if (id == null) {
            item = this.register(block, creator, settings);
        } else {
            item = this.register(id, creator, settings);
        }
        //?} else {
        /*item = this.register(block, creator, settings);
         *///?}
        return item;
    }
}
