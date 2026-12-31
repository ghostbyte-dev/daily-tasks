# Glance creates the callbacks of the widget by their class name, but its own rules only keep the
# classes and not their constructors.
-keepclassmembers class * implements androidx.glance.appwidget.action.ActionCallback {
    <init>();
}
