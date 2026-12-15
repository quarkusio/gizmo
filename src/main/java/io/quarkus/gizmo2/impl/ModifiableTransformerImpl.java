package io.quarkus.gizmo2.impl;

import io.quarkus.gizmo2.creator.AccessLevel;
import io.quarkus.gizmo2.creator.ModifierFlag;
import io.quarkus.gizmo2.transformer.ModifiableTransformer;
import io.smallrye.common.constraint.Assert;

public abstract sealed class ModifiableTransformerImpl implements ModifiableTransformer
        permits ClassTransformerImpl, FieldTransformerImpl, MethodTransformerImpl {
    private int addMask;
    private int removeMask;
    private AccessLevel access;

    public void addFlag(final ModifierFlag flag) {
        Assert.checkNotNullParam("flag", flag);
        flag.forEachExclusive(this::removeFlag);
        addMask |= flag.mask();
        removeMask &= ~flag.mask();
    }

    public void removeFlag(final ModifierFlag flag) {
        Assert.checkNotNullParam("flag", flag);
        removeMask |= flag.mask();
        addMask &= ~flag.mask();
    }

    public void access(final AccessLevel access) {
        this.access = Assert.checkNotNullParam("access", access);
    }

    /**
     * {@return the given flags with the recorded changes applied}
     */
    int applyFlags(int flags) {
        flags = flags & ~removeMask | addMask;
        if (access != null) {
            flags = flags & ~AccessLevel.fullMask() | access.mask();
        }
        return flags;
    }
}
