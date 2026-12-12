/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc;

import org.testng.Assert;

/**
 *
 * @author mo-lave
 */
public class FormAssert {
    public static Boolean assertSubTypeRecognized(MajorRecord record, String subType, Class subTypeClass ) {
        var form = record;
        var subForm = form.getSubType(subType);
        Assert.assertEquals(subForm.getClass(), subTypeClass, "Subrecord type not found;");
        return true;
    }
}
