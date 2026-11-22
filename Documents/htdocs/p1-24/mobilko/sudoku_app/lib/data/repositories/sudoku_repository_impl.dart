import '../../domain/entities/sudoku_puzzle.dart';
import '../../domain/repositories/sudoku_repository.dart';
import '../datasources/sudoku_remote_data_source.dart';

class SudokuRepositoryImpl implements SudokuRepository {
  SudokuRepositoryImpl(this.remote);
  final SudokuRemoteDataSource remote;

  @override
  Future<SudokuPuzzle> generate({required String difficulty}) =>
      remote.generate(difficulty: difficulty);
}
