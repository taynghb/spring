import 'package:dio/dio.dart';
import '../models/sudoku_model.dart';

abstract class SudokuRemoteDataSource {
  Future<SudokuModel> generate({required String difficulty});
}

class SudokuRemoteDataSourceImpl implements SudokuRemoteDataSource {
  SudokuRemoteDataSourceImpl(this.dio);
  final Dio dio;

  @override
  Future<SudokuModel> generate({required String difficulty}) async {
    final response = await dio.get(
      '/sudokugenerate',
      queryParameters: {
        'width': 3,
        'height': 3,
        'difficulty': difficulty,
      },
    );
    if (response.data is! Map<String, dynamic>) {
      throw const FormatException('Unexpected API response.');
    }
    return SudokuModel.fromJson(response.data as Map<String, dynamic>);
  }
}
