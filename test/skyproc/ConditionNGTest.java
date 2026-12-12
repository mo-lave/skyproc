/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import org.testng.Assert;
import static org.testng.Assert.*;
import org.testng.annotations.Test;
import skyproc.Condition.P_NoParams;

/**
 *
 * @author mo-lave
 */
public class ConditionNGTest {
    
    public ConditionNGTest() {
    }

    @Test
    public void testP_NoParams_SurvivalModeFunctionsRecognized() {
        Assert.assertNotNull(Condition.getScript(734));
        Assert.assertNotNull(Condition.getScript(735));
    }
    
}
