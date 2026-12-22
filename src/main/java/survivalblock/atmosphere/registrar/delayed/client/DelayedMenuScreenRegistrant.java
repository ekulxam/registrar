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
//? if >=26.4 {
package survivalblock.atmosphere.registrar.delayed.client;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import survivalblock.atmosphere.registrar.delayed.DelayedRegistrant;
import survivalblock.atmosphere.registrar.shared.client.IMenuScreenRegistrant;

import java.util.function.Function;

@SuppressWarnings("unused")
public class DelayedMenuScreenRegistrant extends DelayedRegistrant<MenuScreens.ScreenConstructor<?, ?>> implements IMenuScreenRegistrant {
    protected DelayedMenuScreenRegistrant(String modId, Registry<MenuScreens.ScreenConstructor<?, ?>> registry) {
        super(modId, registry);
    }

    protected DelayedMenuScreenRegistrant(Function<String, Identifier> idFunction, Registry<MenuScreens.ScreenConstructor<?, ?>> registry) {
        super(idFunction, registry);
    }

    public DelayedMenuScreenRegistrant(String modId) {
        this(modId, BuiltInClientRegistries.MENU_SCREEN);
    }

    public DelayedMenuScreenRegistrant(Function<String, Identifier> idFunction) {
        this(idFunction, BuiltInClientRegistries.MENU_SCREEN);
    }
}
//?}