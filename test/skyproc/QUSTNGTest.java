/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import org.testng.Assert;
import org.testng.annotations.Test;

/**
 *
 * @author mo-lave
 */
public class QUSTNGTest {
    
    @Test
    public void testQUST_SupportsItemExtraDataAliasSubRecords() {
        final String itemExtraDataAliasItemTypeCode = "COED";
        final String referenceAliasTypeCode = "ALST";
        Assert.assertTrue(
            new QUST()
                .getSubType(referenceAliasTypeCode)
                .isSubRecordTypeSpecifiedInMajorRecords(itemExtraDataAliasItemTypeCode)
        );
    }
    
}
