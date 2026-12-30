package com.orbitcircles.widget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

/* loaded from: classes.dex */
final class BatterySources {
    static final String PHONE = "phone";

    BatterySources() {
    }

    static final class Page {
        final String detail;
        final String id;
        final int level;
        final String name;
        final boolean utility;
        final String value;

        Page(String str, String str2, int i) {
            this(str, str2, i, (i < 0 || i > 100) ? "—%" : i + "%", "", false);
        }

        Page(String str, String str2, int i, String str3, String str4, boolean z) {
            this.id = str;
            this.name = str2;
            this.level = (i < 0 || i > 100) ? -1 : i;
            this.value = str3;
            this.detail = str4;
            this.utility = z;
        }

        static Page utility(String str, String str2, int i, String str3, String str4) {
            return new Page("utility:" + str, str2, i, str3, str4, true);
        }

        boolean phone() {
            return BatterySources.PHONE.equals(this.id);
        }

        boolean accessory() {
            return (phone() || this.utility) ? false : true;
        }

        boolean available() {
            if (this.utility) {
                if (!this.value.equals("—")) {
                    return true;
                }
            } else if (this.level >= 0) {
                return true;
            }
            return false;
        }

        String text() {
            return this.value;
        }

        String reading() {
            return available() ? this.value : "Unavailable";
        }
    }

    static List<Page> pages(int i, List<Page> list) {
        return pages(i, list, Collections.emptyList());
    }

    static List<Page> pages(int i, List<Page> list, List<Page> list2) {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new Page(PHONE, "Phone", i));
        HashSet hashSet = new HashSet();
        hashSet.add(PHONE);
        for (Page page : list) {
            if (page != null && hashSet.add(page.id)) {
                arrayList.add(page);
            }
        }
        for (Page page2 : list2) {
            if (page2 != null && hashSet.add(page2.id)) {
                arrayList.add(page2);
            }
        }
        return Collections.unmodifiableList(arrayList);
    }

    static int index(List<Page> list, String str) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(str)) {
                return i;
            }
        }
        return 0;
    }

    static Page selected(List<Page> list, String str) {
        return list.get(index(list, str));
    }

    static String cycle(List<Page> list, String str, int i) {
        return list.get(Math.floorMod(index(list, str) + (i < 0 ? -1 : 1), list.size())).id;
    }

    static String autoNext(List<Page> list, String str, boolean z) {
        int index = index(list, str);
        for (int i = 1; i <= list.size(); i++) {
            Page page = list.get((index + i) % list.size());
            if ((!page.utility || z) && page.available()) {
                return page.id;
            }
        }
        return str;
    }

    static boolean autoDue(long j, long j2, long j3) {
        return j2 >= 0 && j >= j2 && j3 > 0 && j - j2 >= j3;
    }

    static int percent(long j, long j2) {
        if (j2 <= 0 || j < 0 || j > j2) {
            return -1;
        }
        return (int) Math.round(((j2 - j) * 100.0d) / j2);
    }
}
