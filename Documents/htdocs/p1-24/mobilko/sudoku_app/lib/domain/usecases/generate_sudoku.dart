import '../entities/sudoku_puzzle.dart';
import '../repositories/sudoku_repository.dart';

class GenerateSudoku {
  GenerateSudoku(this.repository);
  final SudokuRepository repository;

  Future<SudokuPuzzle> call(String difficulty) =>
      repository.generate(difficulty: difficulty);
}
