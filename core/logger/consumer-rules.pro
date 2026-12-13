# Strip debug logs in production builds via R8
-assumenosideeffects class com.vikas.logger.ProductionLogger {
    public void d(java.lang.String, java.lang.String, java.lang.Throwable);
    public void i(java.lang.String, java.lang.String, java.lang.Throwable);
}
