package skyproc;

import java.util.HashMap;
import java.util.Map;
import java.util.zip.DataFormatException;
import lev.LImport;
import lev.LInChannel;
import skyproc.exceptions.BadParameter;
import skyproc.exceptions.BadRecord;

/*
 * To change this template, choose Tools | Templates and open the template in
 * the editor.
 */
/**
 *
 * @author Justin Swanson
 */
public class SubRecordsStream extends SubRecordsDerived {

    private class ImportParser {
        private final LImport input;
        private final SubRecordsStream stream;
        private final Boolean isStreamMode;
        
        public ImportParser(LImport input, SubRecordsStream stream, Boolean isStreamMode) {
            this.input = input;
            this.stream = stream;
            this.isStreamMode = isStreamMode;
        }
        
        public LImport parse(String nextType, Mod srcMod) throws BadParameter, BadRecord, DataFormatException {
            if (this.isStreamedRecord()) {
                return this.parseStreamedRecordData(nextType);
            }
            SubRecord record = stream.getSilent(nextType);
            return this.parseRegularRecordData(record, srcMod);
        }
        
        private Boolean isStreamedRecord() {
            return isStreamMode && (input instanceof RecordShrinkArray || input instanceof LInChannel);
        }
        
        private LImport parseStreamedRecordData(String nextType) {
            String standardType = prototype.get(nextType).getType();
            if (!pos.containsKey(standardType)) {
                long position = input.pos();
                pos.put(standardType, new RecordLocation(position));
            } else {
                pos.get(standardType).num++;
            }
            input.skip(prototype.get(nextType).getRecordLength(input));
            return input;
        }

        private LImport parseRegularRecordData(SubRecord record, Mod srcMod) throws BadParameter, BadRecord, DataFormatException  {
            record.parseData(record.extractRecordData(input), srcMod);
            return input;
        }
    }
    
    protected Map<String, RecordLocation> pos = new HashMap<>(0);
    MajorRecord major;

    SubRecordsStream(SubPrototype proto) {
	super(proto);
    }

    @Override
    public void setMajor(MajorRecord in) {
	major = in;
    }

    @Override
    public boolean shouldExport(String t) {
	if (map.containsKey(t)) {
	    return shouldExport(map.get(t));
	} else if (pos.containsKey(t)) {
	    SubRecord s = get(t);
	    return shouldExport(s);
	} else {
	    return shouldExport(prototype.get(t));
	}
    }

    @Override
    public SubRecord get(String in) {
	SubRecord s = null;
	if (map.containsKey(in)) {
	    s = map.get(in);
	} else if (prototype.contains(in)) {
	    s = createFromPrototype(in);
	    try {
		loadFromPosition(s);
	    } catch (BadRecord | BadParameter | DataFormatException ex) {
		SPGlobal.logException(ex);
		return s;
	    }
	}
	return s;
    }

    @Override
    public void remove(String in) {
	super.remove(in);
	if (pos.containsKey(in)) {
	    pos.remove(in);
	}
    }

    @Override
    void clear() {
	super.clear();
	pos.clear();
    }

    @Override
    void importSubRecords(LImport in, Mod srcMod) throws BadRecord, BadParameter, DataFormatException {
	while (!in.isDone()) {
	    importSubRecord(in, srcMod);
	}
	// Print compressed summary
	int counter = 0;
	String print = "";
	if (SPGlobal.logMods){
	    for (String type : getTypes()) {
		RecordLocation r = pos.get(type);
		if (r != null) {
		    print += type + " [" + r.pos + "](" + r.num + ") ";
		    counter++;
		    if (counter == 5) {
			SPGlobal.logMod(srcMod, "", print);
			print = "";
			counter = 0;
		    }
		}
	    }
	    if (counter > 0) {
		SPGlobal.logMod(srcMod, "Stream", print);
	    }
	}
    }

    @Override
    void importSubRecord(LImport in, Mod srcMod) throws BadRecord, DataFormatException, BadParameter {
	String nextType = Record.getNextType(in);
        parseSubRecord(nextType, in, srcMod);
    }

    public LImport parseSubRecord(String nextType, LImport in, Mod srcMod) throws BadParameter, BadRecord, DataFormatException {
        if (contains(nextType)) {
            return new ImportParser(in, this, SPGlobal.streamMode).parse(nextType, srcMod);
        }
        throw throwBadRecord(nextType);
    }
    
    private BadRecord throwBadRecord(String nextType) throws BadRecord {
        var pluginName = this.major.getModImportedFrom();
        var editorID = this.major.getEDID();
        return new BadRecord(String.format("Form %s, Mod %s: %s", editorID, pluginName, getTypes().get(0) + " doesn't know what to do with " + getArticle(nextType) + " " + nextType + " record."));
    }

    public SubRecord getSilent(String nextType) {
	if (map.containsKey(nextType)) {
	    return map.get(nextType);
	} else {
	    return createFromPrototype(nextType);
	}
    }

    void loadFromPosition(SubRecord s) throws BadRecord, BadParameter, DataFormatException {
	if (SPGlobal.streamMode) {
	    RecordLocation position = pos.get(s.getType());
	    if (position != null) {
		try {
		    major.srcMod.input.pos(position.pos);
		    if (SPGlobal.debugStream && SPGlobal.logging()) {
			if (!major.equals(SPGlobal.lastStreamed)) {
                            if (SPGlobal.logMods){
                                SPGlobal.logMod(major.srcMod, "Stream", "Streaming from " + major);
                            }
			    SPGlobal.lastStreamed = major;
			}
		    }
		    for (int i = 0; i < position.num; i++) {
			s.parseData(s.extractRecordData(major.srcMod.input), major.srcMod);
		    }
		    pos.remove(s.getType());
		} catch (BadRecord | BadParameter | DataFormatException e) {
		    SPGlobal.logError("Stream Error", "Error streaming subrecord type " + s.getType() + " from " + major);
		    throw e;
		}
	    }
	}
    }

    private String getArticle(String nextType) {
        // Reference: http://web.archive.org/web/20260119144218/https://www.geeksforgeeks.org/java/java-program-to-check-whether-the-character-is-vowel-or-consonant/
        String vowels = "aeiouAEIOU";
        final boolean isVowel = vowels.indexOf(nextType.charAt(0)) == -1;
        if (isVowel) {
            return "a";
        }
        return "an";
    }

    protected static class RecordLocation {

	long pos;
	int num = 1;

	RecordLocation(long pos) {
	    this.pos = pos;
	}
    }
}
