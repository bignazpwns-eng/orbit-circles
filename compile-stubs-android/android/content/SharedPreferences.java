package android.content;
public interface SharedPreferences{String getString(String a,String b);Editor edit();interface Editor{Editor putString(String a,String b);void apply();}}