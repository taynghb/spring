import '../../domain/entities/sudoku_puzzle.dart';

class SudokuModel extends SudokuPuzzle {
  const SudokuModel({required super.puzzle, required super.solution});

  factory SudokuModel.fromJson(Map<String, dynamic> json) {
    final rawPuzzle = json['puzzle'] as List<dynamic>;
    final rawSolution = json['solution'] as List<dynamic>;
    final puzzle = rawPuzzle.map((row) => (row as List<dynamic>)
        .map<int?>((cell) => cell == null ? null : (cell as num).toInt())
        .toList()).toList();
    final solution = rawSolution.map((row) => (row as List<dynamic>)
        .map<int>((cell) => (cell as num).toInt()).toList()).toList();

    if (puzzle.length != 9 || solution.length != 9 ||
        puzzle.any((row) => row.length != 9) ||
        solution.any((row) => row.length != 9)) {
      throw const FormatException('API returned an invalid Sudoku grid.');
    }
    return SudokuModel(puzzle: puzzle, solution: solution);
  }
}
