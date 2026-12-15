/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package skyproc;

import java.util.ArrayList;
import java.util.Iterator;

/**
 *
 * @author Justin Swanson
 */
class SubRecordsDerived extends SubRecords {

    protected SubPrototype prototype;

    public SubRecordsDerived(SubPrototype proto) {
	this.prototype = proto;
    }

    @Override
    public void setPrototype(SubPrototype proto) {
	prototype = proto;
    }

    @Override
    public SubPrototype getPrototype() {
	return prototype;
    }

    @Override
    public boolean shouldExport(SubRecord s) {
	return prototype.forceExport.contains(s.getType()) || super.shouldExport(s);
    }

    public boolean shouldExport(String t) {
        // Why: If key represented by variable 'in' is does not exist, map.get(in) will return null.
        // Therefore, checking for map.contains(in) is not necessary. However, if null values are
        // permitted, get the mapped value first. map.get(t) != null implies map.containsKey(t)
        //
        // Reference: http://web.archive.org/web/20261120033554/https://docs.oracle.com/en/java/javase/27/docs/api/java.base/java/util/Map.html#get%28java.lang.Object%29
        
        var value = map.get(t);
	if (value != null) {
	    return shouldExport(value);
	}
        return shouldExport(prototype.get(t));
    }

    @Override
    public boolean contains(String t) {
	return prototype.contains(t);
    }

    public boolean containsStrict(String t) {
	return super.contains(t);
    }

    @Override
    public SubRecord get(String in) {
	SubRecord s = null;
	if (map.containsKey(in)) {
	    s = map.get(in);
	} else if (prototype.contains(in)) {
	    s = createFromPrototype(in);
	}
	return s;
    }

    SubRecord createFromPrototype(String in) {
	SubRecord s = prototype.get(in).getNew(in);
	add(s);
	return s;
    }

    @Override
    public Iterator<SubRecord> iterator() {
	ArrayList<SubRecord> list = new ArrayList<>();
	for (String t : prototype.listExport) {
	    if (shouldExport(t)) {
		list.add(get(t));
	    }
	}
	return list.iterator();
    }

    @Override
    public ArrayList<String> getTypes() {
	return prototype.listExtensive;
    }

    @Override
    public ArrayList<String> getTopLevelTypes() {
	return prototype.listExport;
    }

    class DerivedIterator implements Iterator<SubRecord> {

	Iterator<String> list;

	DerivedIterator() {
	    list = prototype.listExport.iterator();
	}

	@Override
	public boolean hasNext() {
	    return list.hasNext();
	}

	@Override
	public SubRecord next() {
	    return get(list.next());
	}

	@Override
	public void remove() {
	}
    }
}
