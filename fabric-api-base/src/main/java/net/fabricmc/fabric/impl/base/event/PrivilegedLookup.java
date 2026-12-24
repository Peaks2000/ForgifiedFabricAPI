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

package net.fabricmc.fabric.impl.base.event;

import java.lang.classfile.ClassFile;
import java.lang.constant.ClassDesc;
import java.lang.constant.ConstantDescs;
import java.lang.constant.MethodTypeDesc;
import java.lang.invoke.MethodHandles;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Hidden classes can only be defined using a lookup with full privilege access. On NeoForge, every mod lives in its own module,
 * and {@link MethodHandles#privateLookupIn} does not grant that across module boundaries. It does however allow us to define
 * a class in the package of the target, which is able to create the lookup we need.
 */
final class PrivilegedLookup {
	private static final String METHOD_NAME = "lookup";
	private static final ClassDesc CD_METHOD_HANDLES = ClassDesc.of("java.lang.invoke.MethodHandles");
	private static final MethodTypeDesc MTD_LOOKUP = MethodTypeDesc.of(ConstantDescs.CD_MethodHandles_Lookup);
	private static final AtomicInteger COUNTER = new AtomicInteger();

	static MethodHandles.Lookup in(Class<?> type) throws IllegalAccessException {
		MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(type, MethodHandles.lookup());

		if (lookup.hasFullPrivilegeAccess()) {
			return lookup;
		}

		ClassDesc self = ClassDesc.of(type.getPackageName(), "FabricEvent$Lookup" + COUNTER.getAndIncrement());
		byte[] bytes = ClassFile.of().build(self, cb -> cb
				.withFlags(ClassFile.ACC_FINAL | ClassFile.ACC_SUPER | ClassFile.ACC_SYNTHETIC)
				.withMethodBody(METHOD_NAME, MTD_LOOKUP, ClassFile.ACC_STATIC, code -> code
						.invokestatic(CD_METHOD_HANDLES, METHOD_NAME, MTD_LOOKUP)
						.areturn()));

		try {
			Class<?> cls = lookup.defineClass(bytes);
			return (MethodHandles.Lookup) lookup.findStatic(cls, METHOD_NAME, java.lang.invoke.MethodType.methodType(MethodHandles.Lookup.class)).invokeExact();
		} catch (IllegalAccessException | RuntimeException | Error e) {
			throw e;
		} catch (Throwable t) {
			throw new RuntimeException("Failed to create lookup for " + type, t);
		}
	}

	private PrivilegedLookup() {
	}
}
