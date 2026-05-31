package com.campuslostfound;

import java.util.List;

// Interface = contract/promise (Week 3).
// Any class that implements Searchable promises it can do these two things.
// DatabaseHelper implements this, meaning it "can search" and "can get all items".
public interface Searchable {
    List<String[]> searchItems(String keyword) throws DatabaseException;
    List<String[]> getItems() throws DatabaseException;
}
