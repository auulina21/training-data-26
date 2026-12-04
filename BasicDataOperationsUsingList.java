import java.util.Vector;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BasicDataOperationsUsingList {
    private static final String SELECTION_FILE_PREFIX = "list/Integer.selection";
    private boolean listSorted = false;
    private boolean arraySorted = false;
    private Integer valueToSearch;
    private Integer[] valueArray;
    private List<Integer> valueList;

    BasicDataOperationsUsingList(Integer valueToSearch, Integer[] valueArray) {
        this.valueToSearch = valueToSearch;
        this.valueArray = valueArray.clone();
        this.valueList = new Vector<>(Arrays.asList(valueArray.clone()));
    }

    public void executeDataOperations(Integer threshold) {

        System.out.println("List: до сортування");
        analyzeCondition(valueList, listSorted, threshold);
        findInList();
        locateMinMaxInList();
        
        sortList();
        System.out.println("List: після сортування");
        analyzeCondition(valueList, listSorted, threshold);
        
        findInList();
        locateMinMaxInList();

        System.out.println("Масив: до сортування");
        analyzeCondition(valueArray, arraySorted, threshold);
        findInArray();
        locateMinMaxInArray();

        performArraySorting();
        System.out.println("Масив: після сортування");
        analyzeCondition(valueArray, arraySorted, threshold);
        
        findInArray();
        locateMinMaxInArray();

        DataFileHandler.writeArrayToFile(valueList.toArray(new Integer[0]), BasicDataOperations.SORTED_FILE_PREFIX + ".list.data");
        DataFileHandler.writeArrayToFile(valueArray, BasicDataOperations.SORTED_FILE_PREFIX + ".array.data");
    }

    void performArraySorting() {
        long timeStart = System.nanoTime();

        Arrays.sort(valueArray);
        arraySorted = true;

        PerformanceTracker.displayOperationTime(timeStart, "сортування масиву Integer[]");
    }

    void findInArray() {

        String operationName = "пошук елемента '" + valueToSearch + "' в масивi Integer[], " + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position = -1;
        if (arraySorted) {
            position = Arrays.binarySearch(valueArray, valueToSearch);
        } else {
            for (int i = 0; i < valueArray.length; i++) {
                if (valueArray[i].compareTo(valueToSearch) == 0) {
                    position = i;
                    break;
                }
            }
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в масивi за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в масиві.");
        }
    }

    void locateMinMaxInArray() {
        if (valueArray == null || valueArray.length == 0) {
            System.out.println("Масив є пустим або не ініціалізованим.");
            return;
        }

        String operationName = "визначення мінімального і максимального значення в масивi Integer[], " + (arraySorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Integer minValue = valueArray[0];
        Integer maxValue = valueArray[0];

        if (arraySorted) {

            maxValue = valueArray[valueArray.length - 1];
        } else {
            for (Integer currentValue : valueArray) {
                if (currentValue.compareTo(minValue) < 0) {
                    minValue = currentValue;
                }
                if (currentValue.compareTo(maxValue) > 0) {
                    maxValue = currentValue;
                }
            }
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в масивi: " + minValue);
        System.out.println("Найбільше значення в масивi: " + maxValue);
    }

    void findInList() {

        String operationName = "пошук елемента '" + valueToSearch + "' в Vector<Integer>, " + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        int position = -1;
        if (listSorted) {
            position = Collections.binarySearch(valueList, valueToSearch);
        } else {
            int index = 0;
            for (Integer value : valueList) {
                if (value.compareTo(valueToSearch) == 0) {
                    position = index;
                    break;
                }
                index++;
            }
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        if (position >= 0) {
            System.out.println("Елемент '" + valueToSearch + "' знайдено в Vector за позицією: " + position);
        } else {
            System.out.println("Елемент '" + valueToSearch + "' відсутній в Vector.");
        }
    }

    void locateMinMaxInList() {
        if (valueList == null || valueList.isEmpty()) {
            System.out.println("Колекція Vector є пустою або не ініціалізованою.");
            return;
        }

        String operationName = "визначення мінімального і максимального значення в Vector<Integer>, " + (listSorted ? "після сортування" : "до сортування");
        long timeStart = System.nanoTime();

        Integer minValue;
        Integer maxValue;

        if (listSorted) {

            minValue = valueList.get(0);
            maxValue = valueList.get(valueList.size() - 1);
        } else {
            minValue = Collections.min(valueList);
            maxValue = Collections.max(valueList);
        }

        PerformanceTracker.displayOperationTime(timeStart, operationName);

        System.out.println("Найменше значення в List: " + minValue);
        System.out.println("Найбільше значення в List: " + maxValue);
    }

    void sortList() {
        long timeStart = System.nanoTime();

        Collections.sort(valueList);
        listSorted = true;

        PerformanceTracker.displayOperationTime(timeStart, "сортування Vector<Integer>");
    }

    public int analyzeCondition(Integer[] values, boolean sorted, Integer threshold) {
        String conditionDescription = "значення, менші за " + threshold;
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("масив Integer[]: вибірка даних " + phase + ". Умова: " + conditionDescription);
        String operationName = "вибірка даних: масив Integer[], " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        Integer[] matches;
        int count;
        int inspected;
        if (sorted) {
            long searchStart = System.nanoTime();
            int index = Arrays.binarySearch(values, threshold);
            int boundary = index >= 0 ? index : -index - 1;
            while (boundary > 0 && values[boundary - 1].compareTo(threshold) >= 0) boundary--;
            matches = Arrays.copyOfRange(values, 0, boundary);
            count = matches.length;
            inspected = Math.max(1, 32 - Integer.numberOfLeadingZeros(values.length));
            // Keep the timed section limited to the search and range copy.
            PerformanceTracker.displayOperationTime(searchStart, operationName);
        } else {
            long operationStart = System.nanoTime();
            matches = new Integer[values.length];
            count = 0;
            inspected = 0;
            for (Integer value : values) {
                inspected++;
                if (value < threshold) matches[count++] = value;
            }
            matches = Arrays.copyOf(matches, count);
            PerformanceTracker.displayOperationTime(operationStart, operationName);
        }
        System.out.println(sorted ? "Алгоритм: binarySearch і копіювання діапазону; кількість порівнянь бібліотеки не вимірюється." : "Переглянуто елементів: " + inspected);
        DataFileHandler.writeArrayToFile(matches, SELECTION_FILE_PREFIX + ".array." + (sorted ? "after" : "before") + ".data");
        System.out.println("У масиві знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        return count;
    }

    public int analyzeCondition(List<Integer> values, boolean sorted, Integer threshold) {
        String conditionDescription = "значення, менші за " + threshold;
        String phase = sorted ? "після сортування" : "до сортування";
        System.out.println("Vector<Integer>: вибірка даних " + phase + ". Умова: " + conditionDescription);
        String operationName = "вибірка даних: Vector<Integer>, " + phase + ", умова: " + conditionDescription;
        long timeStart = System.nanoTime();
        java.util.List<Integer> matches;
        int count;
        int inspected;
        if (sorted) {
            int index = Collections.binarySearch(values, threshold);
            int boundary = index >= 0 ? index : -index - 1;
            while (boundary > 0 && values.get(boundary - 1).compareTo(threshold) >= 0) boundary--;
            matches = new java.util.ArrayList<>(values.subList(0, boundary));
            count = matches.size();
            inspected = Math.max(1, 32 - Integer.numberOfLeadingZeros(values.size()));
            PerformanceTracker.displayOperationTime(timeStart, operationName);
        } else {
            matches = new java.util.ArrayList<>(values.size());
            int seen = 0;
            java.util.ListIterator<Integer> cursor = values.listIterator();
            while (cursor.hasNext()) {
                Integer value = cursor.next();
                seen++;
                if (value < threshold) matches.add(value);
            }
            count = matches.size();
            inspected = seen;
            PerformanceTracker.displayOperationTime(timeStart, operationName);
        }
        System.out.println(sorted ? "Алгоритм: binarySearch і копіювання діапазону; кількість порівнянь бібліотеки не вимірюється." : "Переглянуто елементів: " + inspected);
        DataFileHandler.writeArrayToFile(matches.toArray(new Integer[0]), SELECTION_FILE_PREFIX + ".list." + (sorted ? "after" : "before") + ".data");
        System.out.println("У List знайдено " + count + " входжень (повтори враховано). Умова: " + conditionDescription + ".");
        return count;
    }
}
