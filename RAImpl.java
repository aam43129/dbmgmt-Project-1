package uga.csx370.mydbimpl;

import uga.csx370.mydb.*;
import java.util.*;


public class RAImpl implements RA {

    @Override
    public Relation select(Relation rel, Predicate p) {
        if (rel == null) {
            throw new IllegalArgumentException("Cannot select from a null relation");
        }
        if (p == null) {
            throw new IllegalArgumentException("Predicate cannot be null");
        }

        Relation result = new RelationBuilder()
                .attributeNames(new ArrayList<>(rel.getAttrs()))
                .attributeTypes(new ArrayList<>(rel.getTypes()))
                .build();

        for (int i = 0; i < rel.getSize(); i++) {
            List<Cell> row = rel.getRow(i);
            if (p.check(row)) {
                result.insert(row);
            }
        }

        return result;
    }

    @Override
    public Relation project(Relation rel, List<String> attrs) {
        if (rel == null) {
            throw new IllegalArgumentException("Cannot project from a null relation");
        }
        if (attrs == null || attrs.isEmpty()) {
            throw new IllegalArgumentException("attrs cannot be null/empty");
        }

        // Validate attrs exist + build output schema
        List<String> outAttrs = new ArrayList<>();
        List<Type> outTypes = new ArrayList<>();
        List<Integer> idxs = new ArrayList<>();

        for (String a : attrs) {
            if (!rel.hasAttr(a)) {
                throw new IllegalArgumentException(
                        "Attribute not found in relation: " + a
                );
            }
            int idx = rel.getAttrIndex(a);
            idxs.add(idx);
            outAttrs.add(a);
            outTypes.add(rel.getTypes().get(idx));
        }

        Relation result = new RelationBuilder()
                .attributeNames(outAttrs)
                .attributeTypes(outTypes)
                .build();

        // Copy only selected columns for each row
        for (int i = 0; i < rel.getSize(); i++) {
            List<Cell> row = rel.getRow(i);
            List<Cell> newRow = new ArrayList<>(idxs.size());

            for (int idx : idxs) {
                newRow.add(row.get(idx));
            }

            result.insert(newRow);
        }

        return result;
    }


    @Override
    public Relation union(Relation rel1, Relation rel2) {
        //make sure both tables are the same size before starting
        if (!rel1.getTypes().equals(rel2.getTypes())) {
            throw new IllegalArgumentException("Relations are not union-compatible (types don't match).");
        } //if statement

        //setting up the table for the results
        Relation resultsTable = new RelationBuilder()
                .attributeNames(rel1.getAttrs())
                .attributeTypes(rel1.getTypes())
                .build();

        //get the rows while maintaining order and removing any duplicate rows
        java.util.Set<List<Cell>> tableRows = new java.util.LinkedHashSet<>();

        //add the rows from both tables
        for (int i = 0; i < rel1.getSize(); i++) {
            tableRows.add(rel1.getRow(i));
        } //for loop
        for (int i = 0; i < rel2.getSize(); i++) {
            tableRows.add(rel2.getRow(i));
        } //for loop

        //add the unique table rows into the results' table
        for (List<Cell> row : tableRows) {
            resultsTable.insert(row);
        } //for loop

        return resultsTable;
    } //union method


    @Override
    public Relation intersect(Relation rel1, Relation rel2) {

        //make sure both tables are the same size before starting
        if (!rel1.getTypes().equals(rel2.getTypes())) {
            throw new IllegalArgumentException("Relations are not union-compatible (types don't match).");
        } //if statement

        //setting up the table for the results
        Relation resultsTable = new RelationBuilder()
                .attributeNames(rel1.getAttrs())
                .attributeTypes(rel1.getTypes())
                .build();

        //store the rows of rel1 in a set so that it is easier and quicker to look up
        java.util.Set<List<Cell>> rel1Rows = new java.util.HashSet<>();
        for (int i = 0; i < rel1.getSize(); i++) {
            rel1Rows.add(rel1.getRow(i));
        } //for loop

        //loop through rel2 to make sure when it is combined with rel1 that there will be no duplicates
        java.util.Set<List<Cell>> addToResults = new java.util.HashSet<>();
        for (int i = 0; i < rel2.getSize(); i++) {
            List<Cell> rel2Rows = rel2.getRow(i);
            if (rel1Rows.contains(rel2Rows) && !addToResults.contains(rel2Rows)) {
                resultsTable.insert(rel2Rows);
                addToResults.add(rel2Rows);
            } //if statement
        } //for loop

        return resultsTable;
    } //intersect method

    @Override
    public Relation diff(Relation rel1, Relation rel2) {
        // Both relations must have the same number of attributes AND
        // the data type of their corresponding attributes must be the same

        if (rel1 == null || rel2 == null){
            throw new IllegalArgumentException("Cannot pass null values into diff");
        } else if (rel1.getAttrs().size() != rel2.getAttrs().size()) {
            throw new IllegalArgumentException("Attribute Counts do not match");
        }

        for (int i = 0; i < rel1.getTypes().size(); i++) {
            if (rel1.getTypes().get(i) != rel2.getTypes().get(i)) {
                throw new IllegalArgumentException("Mismatched types!");
            }
        }

        Relation result = new RelationBuilder()
                .attributeNames(rel1.getAttrs())
                .attributeTypes(rel1.getTypes())
                .build();

        for (int i = 0; i < rel1.getSize(); i++) {
            List<Cell> rowA = rel1.getRow(i);
            List<Cell> rowB = rel2.getRow(i);
            boolean onlyInA = false;
            int j =0;
            while (j < rel1.getAttrs().size() && !onlyInA) {
                if (!rowA.get(j).equals(rowB.get(j))) {
                    onlyInA = true;
                }
                j++;
            }
            if (onlyInA) {
                result.insert(rowA);
            }
        }

        return result;
    }

    @Override
    public Relation rename(Relation rel, List<String> origAttr, List<String> renamedAttr) {
        if (origAttr.size() != renamedAttr.size()) {
            String mismatchingArgs = "Original attributes and renamed attributes do not have matching argument counts";
            throw new IllegalArgumentException(mismatchingArgs);
        }

        for (String attribute : origAttr) {
            if (!rel.getAttrs().contains(attribute)) {
                throw new IllegalArgumentException(attribute + " is not present in rel");
            }
        }

        Relation ret = new RelationBuilder()
                .attributeNames(renamedAttr)
                .attributeTypes(rel.getTypes())
                .build();

        return rel;
    }

    @Override
    public Relation cartesianProduct(Relation rel1, Relation rel2) {
        // Check for common attributes. Throws illegal any time an attribute is found in both relations
        for (String aName : rel1.getAttrs()) {
            if (rel2.getAttrs().contains(aName)) {
                throw new IllegalArgumentException("Cannot have a common attribute: " + aName);
            }
        }

        // Build the schema for the cartesian product relation
        // Add the attributes (column names)
        List<String> newAttrs = new ArrayList<>();
        newAttrs.addAll(rel1.getAttrs());
        newAttrs.addAll(rel2.getAttrs());

        // Add the types (data types for each column)
        List<Type> newTypes = new ArrayList<>();
        newTypes.addAll(rel1.getTypes());
        newTypes.addAll(rel2.getTypes());

        // Construct a new relation from your combined information
        Relation cartProd = new RelationBuilder()
                .attributeTypes(newTypes)
                .attributeNames(newAttrs)
                .build();

        // Actual Cartesian Product Part
        // Combine every row of rel1 with every row of rel2
        for (int i = 0; i < rel1.getSize(); i++) {
            // row1 represents the current row in relation 1 we are considering
            List<Cell> row1 = rel1.getRow(i);

            for (int j = 0; j < rel2.getSize(); j++) {
                // row2 represents the current row in relation 2 we are considering
                List<Cell> row2 = rel2.getRow(j);

                // At this point, the cartProd relation only has the correct column names and column data types
                // Therefore we need to fill in each row with the combined information from rel1 and rel2
                List<Cell> combinedRow = new ArrayList<>();
                combinedRow.addAll(row1);
                combinedRow.addAll(row2);
                cartProd.insert(combinedRow);
            }
        }
        return cartProd;
    }

    @Override
    public Relation join(Relation rel1, Relation rel2) {
        if (rel1 == null || rel2 == null) {
            throw new IllegalArgumentException("Cannot join null relations");
        }
        List<String> a1 = rel1.getAttrs();
        List<String> a2 = rel2.getAttrs();
        // Find common attributes
        Set<String> common = new HashSet<>();
        for (String a : a1) {
            if (a2.contains(a)) {
                common.add(a);
            }
        }
        // Common attributes must have matching types
        for (String a : common) {
            int i1 = rel1.getAttrIndex(a);
            int i2 = rel2.getAttrIndex(a);
            if (rel1.getTypes().get(i1) != rel2.getTypes().get(i2)) {
                throw new IllegalArgumentException("Mismatched types for common attribute: " + a);
            }
        }
        // Output schema: all attrs of rel1, then attrs of rel2 that are NOT common
        List<String> outAttrs = new ArrayList<>(a1);
        List<Type> outTypes = new ArrayList<>(rel1.getTypes());
        for (int i = 0; i < a2.size(); i++) {
            String a = a2.get(i);
            if (!common.contains(a)) {
                outAttrs.add(a);
                outTypes.add(rel2.getTypes().get(i));
            }
        }
        Relation result = new RelationBuilder()
                .attributeNames(outAttrs)
                .attributeTypes(outTypes)
                .build();
        // Nested-loop natural join
        for (int i = 0; i < rel1.getSize(); i++) {
            List<Cell> r1 = rel1.getRow(i);
            for (int j = 0; j < rel2.getSize(); j++) {
                List<Cell> r2 = rel2.getRow(j);
                boolean match = true;
                for (String a : common) {
                    if (!r1.get(rel1.getAttrIndex(a)).equals(r2.get(rel2.getAttrIndex(a)))) {
                        match = false;
                        break;
                    }
                }
                if (!match) continue;

                List<Cell> outRow = new ArrayList<>(outAttrs.size());
                outRow.addAll(r1);

                for (int k = 0; k < a2.size(); k++) {
                    String a = a2.get(k);
                    if (!common.contains(a)) {
                        outRow.add(r2.get(k));
                    }
                }

                result.insert(outRow);
            }
        }

        return result;
    }

    @Override
    public Relation join(Relation rel1, Relation rel2, Predicate p) {
        if (rel1 == null || rel2 == null) {
            throw new IllegalArgumentException("Cannot join null relations");
        }
        if (p == null) {
            throw new IllegalArgumentException("Predicate cannot be null");
        }

        // Must not share attribute names
        for (String a : rel1.getAttrs()) {
            if (rel2.hasAttr(a)) {
                throw new IllegalArgumentException("Theta join cannot have common attribute: " + a);
            }
        }

        // Output schema: rel1 attrs then rel2 attrs
        List<String> outAttrs = new ArrayList<>();
        List<Type> outTypes = new ArrayList<>();

        outAttrs.addAll(rel1.getAttrs());
        outTypes.addAll(rel1.getTypes());
        outAttrs.addAll(rel2.getAttrs());
        outTypes.addAll(rel2.getTypes());

        Relation result = new RelationBuilder()
                .attributeNames(outAttrs)
                .attributeTypes(outTypes)
                .build();

        // Nested-loop theta join
        for (int i = 0; i < rel1.getSize(); i++) {
            List<Cell> r1 = rel1.getRow(i);

            for (int j = 0; j < rel2.getSize(); j++) {
                List<Cell> r2 = rel2.getRow(j);

                List<Cell> combined = new ArrayList<>(r1.size() + r2.size());
                combined.addAll(r1);
                combined.addAll(r2);

                if (p.check(combined)) {
                    result.insert(combined);
                }
            }
        }

        return result;
    }

}