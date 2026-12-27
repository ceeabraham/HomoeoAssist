package com.homeoassist

import com.homeoassist.ai.DrEahmaRequestRouter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrEahmaRequestRouterTest {
    @Test
    fun routesBlendAndInteractionRequestsToSafetyCheck() {
        assertTrue(DrEahmaRequestRouter.isSafetyCheckRequest("can blend Bryonia and Rhus Tox"))
        assertTrue(DrEahmaRequestRouter.isSafetyCheckRequest("check interaction between Bryonia and Rhus Tox"))
        assertTrue(DrEahmaRequestRouter.isSafetyCheckRequest("Can I take Bryonia and Rhus Tox"))
        assertTrue(DrEahmaRequestRouter.isSafetyCheckRequest("Can I take Sulphur with Camphor"))
        assertTrue(DrEahmaRequestRouter.isSafetyCheckRequest("Rhus antidote சொல்"))
        assertTrue(DrEahmaRequestRouter.isSafetyCheckRequest("Bryonia மற்றும் Rhus Tox கலக்கலாமா"))
    }

    @Test
    fun leavesSymptomAndGeneralQueriesOutsideSafetyRouting() {
        assertFalse(DrEahmaRequestRouter.isSafetyCheckRequest("neck pain"))
        assertFalse(DrEahmaRequestRouter.isSafetyCheckRequest("What can you do"))
    }
}
