/*
 * Copyright (c) 2016, 2017, 2018, 2019 FabricMC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package net.fabricmc.fabric.mixin.creativetab.client;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import net.neoforged.neoforge.client.gui.CreativeModeTabPageManager;
import net.neoforged.neoforge.common.CreativeModeTabRegistry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;

import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;

@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeModeInventoryScreenMixin implements FabricCreativeModeInventoryScreen {
	@Shadow
	private static CreativeModeTab selectedTab;

	@Shadow
	@Final
	private CreativeModeTabPageManager pages;

	@Shadow
	private void selectTab(CreativeModeTab tab) {
	}

	@Override
	public boolean switchToPage(int page) {
		if (page < 0 || page >= getPageCount() || page == getCurrentPage()) {
			return false;
		}

		((CreativeModeTabPageManagerAccessor) (Object) pages).invokeSetPage(page, true);
		return true;
	}

	@Override
	public int getCurrentPage() {
		return ((CreativeModeTabPageManagerAccessor) (Object) pages).getCurrentPageIdx();
	}

	@Override
	public int getPageCount() {
		return ((CreativeModeTabPageManagerAccessor) (Object) pages).getPages().size();
	}

	@Override
	public List<CreativeModeTab> getTabsOnPage(int page) {
		// The default tabs are shown on every page, but are not part of NeoForge's pages
		return Stream.concat(
				((CreativeModeTabPageManagerAccessor) (Object) pages).getPages().get(page).stream(),
				CreativeModeTabRegistry.getDefaultTabs().stream().filter(CreativeModeTab::shouldDisplay)
		).toList();
	}

	@Override
	public int getPage(CreativeModeTab creativeModeTab) {
		if (CreativeModeTabRegistry.getDefaultTabs().contains(creativeModeTab)) {
			return getCurrentPage();
		}

		List<List<CreativeModeTab>> tabs = ((CreativeModeTabPageManagerAccessor) (Object) pages).getPages();

		for (int i = 0; i < tabs.size(); i++) {
			if (tabs.get(i).contains(creativeModeTab)) {
				return i;
			}
		}

		return -1;
	}

	@Override
	public boolean hasAdditionalPages() {
		return getPageCount() > 1;
	}

	@Override
	public CreativeModeTab getSelectedTab() {
		return selectedTab;
	}

	@Override
	public boolean setSelectedTab(CreativeModeTab creativeModeTab) {
		Objects.requireNonNull(creativeModeTab, "creativeModeTab");

		if (selectedTab == creativeModeTab) {
			return false;
		}

		int page = getPage(creativeModeTab);

		if (page != getCurrentPage() && !switchToPage(page)) {
			return false;
		}

		selectTab(creativeModeTab);
		return true;
	}
}
