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
    
    protected class QUSTSubType extends QUST {
        public SubRecord getReferenceAliasSubRecord() {
            final String referenceAliasTypeCode = "ALST";
            return this.subRecords
                .getPrototype()
                .get(referenceAliasTypeCode);
        }
    }
            
    @Test
    public void testQUST_SupportsItemExtraDataAliasSubRecords() {
        final String itemExtraDataAliasItemTypeCode = "COED";
        Assert.assertTrue(
            new QUSTSubType()
                .getReferenceAliasSubRecord()
                .isSubRecordTypeSpecifiedInMajorRecords(itemExtraDataAliasItemTypeCode)
        );
    }
    
}
