/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import java.util.ArrayList;
import java.util.zip.DataFormatException;
import lev.LImport;
import static org.testng.Assert.*;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import skyproc.exceptions.BadParameter;
import skyproc.exceptions.BadRecord;

/**
 *
 * @author mo-lave
 */
public class SubRecordsStreamNGTest {
    
    final String testRecordType = "TEST";
    final String majorRecordEditorID = "UnknownForm";
    
    protected class TestSubPrototype extends SubPrototype {
        @Override
        protected void addRecords() {
            add(SubString.getNew(testRecordType, true));
        }
    }
    
    protected class UnknownMajorRecord extends MajorRecord {

        public UnknownMajorRecord(Mod srcMod) {
            this.srcMod = srcMod;
            this.setEDID(majorRecordEditorID);
        }
        
        @Override
        ArrayList<String> getTypes() {
            return new ArrayList<String>() { 
                { 
                    add(testRecordType);
                }
            };
        }
    }
        
    @DataProvider(name = "testTypes")
    public static Object[][] testTypes() {
       return new Object[][] {
           {"UNKN", "an"},
           {"XXXX", "a"},
           {"AAAA", "an"}
       };
    }

    @Test(dataProvider = "testTypes")
    public void testParseSubRecord_throwsDescriptiveBadRecordException_onFail(String type, String article) throws Exception {
        final String pluginName = "Test"; 
        var testOutputMod = new Mod(new ModListing(pluginName, false));
        SPGlobal.setGlobalPatch(testOutputMod);
        BadRecord exception = expectThrows(BadRecord.class, () -> tryParseRecord(testOutputMod, type, pluginName));
        assertEquals(exception.getMessage(), String.format("Form %s, Mod %s.esp: %s doesn't know what to do with %s %s record.", majorRecordEditorID, pluginName, testRecordType, article, type));
    }
    
    protected LImport tryParseRecord(Mod mod, String nextType, String pluginName) throws BadRecord, BadParameter, DataFormatException {
        SubRecordsStream stream = new SubRecordsStream(new TestSubPrototype());
        stream.setMajor(new UnknownMajorRecord(mod));
        return stream.parseSubRecord(nextType, null, mod);
    }
}
