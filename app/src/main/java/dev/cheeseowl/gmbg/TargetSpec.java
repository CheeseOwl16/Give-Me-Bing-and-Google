package dev.cheeseowl.gmbg;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/** Two pinned DEX profiles, selected at runtime. No version gate: unknown versions use the modern profile. */
final class TargetSpec {
    static final String PACKAGE = "com.android.quicksearchbox";
    static final String CERT_SHA = "c9009d01ebf9f5d0302bc71b2fe9aa9a47a432bba17308a3111b75d7b2149025";
    static final String VERSION = "13.1.0.112735";
    static final long CODE = 213010035L;
    static final String APK_SHA = "171dd563dc867104b6f83fbf1569a17efdfbf1b4d07cceffe6ccf7fba3b06b74";
    static final String LEGACY_VERSION = "12.10.0.07203";
    static final long LEGACY_CODE = 212100003L;

    static String F = PACKAGE + ".xiaomi.searchengine.f";
    static String C = PACKAGE + ".xiaomi.searchengine.c";
    static String J = PACKAGE + ".xiaomi.searchengine.j";
    static String UI_LISTENER, UI_VIEW, LAUNCHER, NATIVE_ROW_LISTENER, ITEM_MODEL;
    static String APP_TYPE, CONTACT_TYPE, FUNCTION_TYPE, HISTORY_RECEIVER, VIEW_HOLDER, PARSE_READER;

    record Spec(DiagnosticLog.Hook id, Trace.Kind kind, String owner, String name,
                String result, boolean isStatic, String... params) {}

    static Spec[] HOOKS;
    static Spec[] OBSERVERS;
    static Spec[] NATIVE_HOOKS;

    static { select(CODE); }

    static boolean knownVersion(String version,long code){return VERSION.equals(version) && code==CODE;}

    static void select(long code) {
        boolean legacy = code == LEGACY_CODE;
        F=PACKAGE+".xiaomi.searchengine.f";
        C=PACKAGE+".xiaomi.searchengine.c";
        J=PACKAGE+".xiaomi.searchengine.j";
        UI_LISTENER = legacy ? "y2.U" : "y2.a0";
        UI_VIEW = legacy ? "y2.V" : "y2.b0";
        LAUNCHER = legacy ? "V2.j1" : "V2.p1";
        NATIVE_ROW_LISTENER = legacy ? "I5.d" : "I5.e";
        ITEM_MODEL = legacy ? "n2.g" : "n2.j";
        APP_TYPE = legacy ? "n2.h" : "n2.k";
        CONTACT_TYPE = legacy ? "n2.l" : "n2.o";
        FUNCTION_TYPE = legacy ? "n2.j" : "n2.m";
        HISTORY_RECEIVER = legacy ? "m2.h" : "m2.i";
        VIEW_HOLDER = legacy ? "androidx.recyclerview.widget.h0" : "androidx.recyclerview.widget.g0";
        PARSE_READER = legacy ? "Q3.a" : "R3.a";

        String query = legacy ? "x" : "w";
        String encode = legacy ? "h" : "g";
        String webDirect = legacy ? "N" : "M";
        String webPrepare = legacy ? "K" : "J";
        String activity = legacy ? "G" : "F";
        String foreground = legacy ? "C" : "B";
        String service = legacy ? "P" : "O";
        String special = legacy ? "M" : "L";
        String uiSearch = legacy ? "g" : "h";
        String uiExecute = legacy ? "X" : "Y";

        HOOKS = new Spec[]{
            new Spec(DiagnosticLog.Hook.USER, Trace.Kind.USER, F, "l", "void", false, "java.lang.String"),
            new Spec(DiagnosticLog.Hook.WRITE, Trace.Kind.WRITE, F, "k", "void", false, "java.lang.String"),
            new Spec(DiagnosticLog.Hook.PARSE, Trace.Kind.PARSE, "E2.a", "a", "E2.a", true, PARSE_READER, "boolean"),
            new Spec(DiagnosticLog.Hook.PROPAGATE, Trace.Kind.PROPAGATE, C, "d", "void", false),
            new Spec(DiagnosticLog.Hook.BROWSER, Trace.Kind.BROWSER, LAUNCHER, "c", "void", true,
                "android.content.Context", "android.content.Intent", "java.lang.String", "java.lang.String", "java.util.HashMap"),
            new Spec(DiagnosticLog.Hook.QUERY, Trace.Kind.QUERY, LAUNCHER, query, "boolean", true,
                "android.content.Context", "java.lang.String", "java.lang.String", "java.lang.String", "boolean"),
            new Spec(DiagnosticLog.Hook.TEMPLATE, Trace.Kind.TEMPLATE, F, "h", "java.lang.String", false, "android.content.Context"),
            new Spec(DiagnosticLog.Hook.ITEM, Trace.Kind.ITEM, F, "e", "com.android.quicksearchbox.xiaomi.searchengine.h", false),
            new Spec(DiagnosticLog.Hook.ENCODE, Trace.Kind.ENCODE, LAUNCHER, encode, "java.lang.String", true, "java.lang.String", "java.lang.String"),
            new Spec(DiagnosticLog.Hook.SEARCH_PENDING, Trace.Kind.SEARCH_PENDING, "com.android.quicksearchbox.xiaomi.XiaomiSearch", "onCreate", "void", false, "android.os.Bundle")
        };
        OBSERVERS = new Spec[]{
            new Spec(DiagnosticLog.Hook.COMPLETION, Trace.Kind.COMPLETION, UI_LISTENER, "n", "void", false, "java.lang.String", "java.lang.String", "boolean"),
            new Spec(DiagnosticLog.Hook.UI_SEARCH, Trace.Kind.UI_SEARCH, UI_VIEW, uiSearch, "void", true, UI_VIEW, "java.lang.String", "java.lang.String"),
            new Spec(DiagnosticLog.Hook.UI_EXECUTE, Trace.Kind.UI_EXECUTE, UI_VIEW, uiExecute, "void", false, "java.lang.String", "java.lang.String", "boolean"),
            new Spec(DiagnosticLog.Hook.WEB_DIRECT, Trace.Kind.WEB_DIRECT, LAUNCHER, webDirect, "boolean", true, "android.content.Context", "java.lang.String", "java.lang.String"),
            new Spec(DiagnosticLog.Hook.WEB_PREPARE, Trace.Kind.WEB_PREPARE, LAUNCHER, webPrepare, "boolean", true, "android.content.Context", "java.lang.String", "java.lang.String", "java.lang.String"),
            new Spec(DiagnosticLog.Hook.SUGGEST_JS, Trace.Kind.SUGGEST_JS, "com.android.quicksearchbox.jsapi.l", "searchArgs", "void", false, "java.lang.String"),
            new Spec(DiagnosticLog.Hook.SUGGEST_NATIVE, Trace.Kind.SUGGEST_NATIVE, "com.android.quicksearchbox.appmodule.serviceimpls.OpenAppInterfaceImpl", "jumpBrowser", "boolean", false, "android.content.Context", "java.lang.String", "java.lang.String", "boolean"),
            new Spec(DiagnosticLog.Hook.ACTIVITY_DISPATCH, Trace.Kind.BUSINESS_DISPATCH, LAUNCHER, activity, "boolean", true, "android.content.Context", "android.content.Intent"),
            new Spec(DiagnosticLog.Hook.FOREGROUND_SERVICE_DISPATCH, Trace.Kind.BUSINESS_DISPATCH, LAUNCHER, foreground, "boolean", true, "android.content.Context", "android.content.Intent"),
            new Spec(DiagnosticLog.Hook.SERVICE_DISPATCH, Trace.Kind.BUSINESS_DISPATCH, LAUNCHER, service, "void", true, "android.content.Context", "android.content.Intent"),
            new Spec(DiagnosticLog.Hook.SPECIAL_DISPATCH, Trace.Kind.BUSINESS_DISPATCH, LAUNCHER, special, "void", true, "android.content.Context", "android.content.Intent", "java.lang.String", "java.lang.String")
        };
        NATIVE_HOOKS = new Spec[]{
            new Spec(DiagnosticLog.Hook.NATIVE_ROW, Trace.Kind.NATIVE_ROW, NATIVE_ROW_LISTENER, "onClick", "void", false, "android.view.View"),
            new Spec(DiagnosticLog.Hook.HISTORY_RECEIVE, Trace.Kind.HISTORY_RECEIVE, HISTORY_RECEIVER, "onReceive", "void", false, "android.content.Context", "android.content.Intent")
        };
    }

    static Spec[] all(){
        Spec[] result=new Spec[HOOKS.length+OBSERVERS.length+NATIVE_HOOKS.length];
        System.arraycopy(HOOKS,0,result,0,HOOKS.length);
        System.arraycopy(OBSERVERS,0,result,HOOKS.length,OBSERVERS.length);
        System.arraycopy(NATIVE_HOOKS,0,result,HOOKS.length+OBSERVERS.length,NATIVE_HOOKS.length);return result;
    }

    static Method resolve(ClassLoader loader, Spec spec) throws ReflectiveOperationException {
        Class<?> owner = Class.forName(spec.owner(), false, loader);
        Class<?>[] params = new Class<?>[spec.params().length];
        for (int i=0;i<params.length;i++) params[i] = spec.params()[i].equals("boolean")
            ? boolean.class : Class.forName(spec.params()[i], false, loader);
        Method method = owner.getDeclaredMethod(spec.name(), params);
        if (!method.getReturnType().getName().equals(spec.result()) ||
            Modifier.isStatic(method.getModifiers()) != spec.isStatic() ||
            !Modifier.isPublic(method.getModifiers())) throw new NoSuchMethodException();
        return method;
    }
    private TargetSpec() {}
}
