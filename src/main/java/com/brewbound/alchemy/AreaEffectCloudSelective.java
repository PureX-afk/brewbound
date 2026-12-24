package com.brewbound.alchemy;

/**
 * Duck interface implemented on {@code AreaEffectCloud} via mixin to track Selective Splash state.
 */
public interface AreaEffectCloudSelective {
	boolean brewbound$isSelective();

	void brewbound$setSelective(boolean selective);
}
