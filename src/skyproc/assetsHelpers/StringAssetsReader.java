/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.assetsHelpers;

import java.io.IOException;
import java.util.zip.DataFormatException;
import lev.LShrinkArray;
import skyproc.SubStringPointer;

/**
 *
 * @author mo-lave
 */

public class StringAssetsReader {

    private static final int CHUNK_SIZE = 4;
    private final LShrinkArray in;
    private int numRecords;

    public StringAssetsReader(LShrinkArray rawContent, String strings) throws IOException, DataFormatException {
        in = rawContent;
        setNumRecords()
                .skipFluffChhunkIfNecessary();
    }

    private StringAssetsReader setNumRecords() {
        numRecords = parseNumRecords(in);
        return this;
    }

    private int parseNumRecords(LShrinkArray stream) {
        return hasChunksToParse(stream) ? stream.extractInt(CHUNK_SIZE) : 0;
    }

    private boolean hasChunksToParse(LShrinkArray stream) {
        return stream.available() >= CHUNK_SIZE;
    }

    private StringAssetsReader skipFluffChhunkIfNecessary() {
        if (!hasChunksToParse(in)) {
            return this;
        }
        in.skip(CHUNK_SIZE);
        return this;
    }

    private int getRecordsSize() {
        return numRecords * 8 + 8;
    }

    public skyproc.Mod registerPluginStringLocations(skyproc.Mod plugin, SubStringPointer.Files file) {
        for (int i = 0; i < this.numRecords; i++) {
            var keyLocation = in.extractInt(CHUNK_SIZE);
            var valueLocation = in.extractInt(CHUNK_SIZE) + getRecordsSize();
            plugin.registerString(file, keyLocation, valueLocation);
        }
        return plugin;
    } 
}