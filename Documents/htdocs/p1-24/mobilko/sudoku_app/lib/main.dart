import 'package:flutter/material.dart';
import 'core/di/injection.dart';
import 'presentation/sudoku_app.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  setupDependencies();
  runApp(const SudokuApp());
}
