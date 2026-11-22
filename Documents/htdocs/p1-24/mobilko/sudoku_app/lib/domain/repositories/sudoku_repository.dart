import '../entities/sudoku_puzzle.dart';

abstract class SudokuRepository {
  Future<SudokuPuzzle> generate({required String difficulty});
}
