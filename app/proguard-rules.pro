# 禁用名称混淆，保留原始类名、方法名与字段名
-dontobfuscate

# 启用代码优化与死代码消除 (R8 Shrinking & Optimization)
-optimizationpasses 5
-allowaccessmodification

# 保持 LSPosed 模块入口与所有核心代码
-keep class dev.cheeseowl.gmbg.** { *; }
-keepclassmembers class dev.cheeseowl.gmbg.** { *; }

# 保持 libxposed API 接口
-dontwarn io.github.libxposed.**
-keep class io.github.libxposed.** { *; }

# 保持属性元数据
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# 保持 Android 标准组件构造函数
-keepclassmembers class * extends android.app.Activity {
    <init>(...);
}
-keepclassmembers class * extends android.content.ContentProvider {
    <init>(...);
}
