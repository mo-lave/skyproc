/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc.assetsHelpers;

import java.io.IOException;
import java.util.zip.DataFormatException;
import lev.LShrinkArray;
import org.testng.annotations.Test;

/**
 *
 * @author mo-lave
 */
public class StringAssetsReaderNGTest {
    
    public StringAssetsReaderNGTest() {
    }

    @Test
    public void testStringAssetsReader_HandleSmallerThan4Bytes() throws IOException, DataFormatException {
        var content = new LShrinkArray(new byte[3]);
        var _ = new StringAssetsReader(content, null);
    }
    
}
