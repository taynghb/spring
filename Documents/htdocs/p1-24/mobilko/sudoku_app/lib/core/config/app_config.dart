class AppConfig {
  AppConfig._();

  // Supply at build time:
  // flutter run --dart-define=API_NINJAS_KEY=your_key
  static const apiKey = String.fromEnvironment('API_NINJAS_KEY');
}
