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

package net.fabricmc.fabric.impl.resource.pack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.neoforged.fml.ModList;
import net.neoforged.neoforge.resource.ResourcePackLoader;

import net.minecraft.server.packs.repository.Pack;

import net.fabricmc.fabric.impl.base.toposort.NodeSorting;
import net.fabricmc.fabric.impl.base.toposort.SortableNode;
import net.fabricmc.fabric.impl.resource.pack.ModPackResourcesUtil.Order;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.metadata.CustomValue;

public final class NeoForgePackOrder {
	private NeoForgePackOrder() {
	}

	// NeoForge groups each mod file into a single child pack. Only move packs
	// involved in a Fabric ordering constraint, preserving all other slots.
	public static void sort(List<Pack> packs) {
		Map<String, Node> byPack = new HashMap<>();

		for (int i = 0; i < packs.size(); i++) {
			Pack pack = packs.get(i);
			byPack.put(pack.getId(), new Node(pack, i));
		}

		Map<String, Node> byMod = new HashMap<>();

		for (var file : ModList.get().getModFiles()) {
			Node node = byPack.get(ResourcePackLoader.getPackName(file.getFile()));

			if (node != null) {
				file.getMods().forEach(mod -> byMod.put(mod.getModId(), node));
			}
		}

		var loader = FabricLoader.getInstance();

		for (var mod : loader.getAllMods()) {
			var metadata = mod.getMetadata();
			var order = metadata.getCustomValue(ModPackResourcesUtil.LOAD_ORDER_KEY);
			Node current = byMod.get(metadata.getId());

			if (current == null || order == null || order.getType() != CustomValue.CvType.OBJECT) {
				continue;
			}

			for (Order direction : Order.values()) {
				ModPackResourcesUtil.forEachOrderedMod(order.getAsObject(), direction, id -> {
					Node other = loader.getModContainer(id).map(target -> byMod.get(target.getMetadata().getId())).orElse(null);

					if (other != null && current != other) {
						if (direction == Order.BEFORE) {
							Node.link(current, other);
						} else {
							Node.link(other, current);
						}
					}
				});
			}
		}

		List<Node> ordered = new ArrayList<>();
		List<Integer> slots = new ArrayList<>();

		for (Pack pack : packs) {
			Node node = byPack.get(pack.getId());

			if (node.hasConstraints()) {
				ordered.add(node);
				slots.add(node.index);
			}
		}

		NodeSorting.sort(ordered, "mod resource packs", Comparator.comparingInt(node -> node.index));

		for (int i = 0; i < slots.size(); i++) {
			packs.set(slots.get(i), ordered.get(i).pack);
		}
	}

	private static final class Node extends SortableNode<Node> {
		final Pack pack;
		final int index;

		Node(Pack pack, int index) {
			this.pack = pack;
			this.index = index;
		}

		boolean hasConstraints() {
			return !previousNodes.isEmpty() || !subsequentNodes.isEmpty();
		}

		@Override
		protected String getDescription() {
			return pack.getId();
		}
	}
}
