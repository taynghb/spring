import 'package:flutter/material.dart';

class SudokuBoard extends StatelessWidget {
  const SudokuBoard({
    super.key,
    required this.values,
    required this.fixed,
    required this.selectedRow,
    required this.selectedCol,
    required this.solution,
    required this.onSelect,
  });

  final List<List<int?>> values;
  final List<List<bool>> fixed;
  final int? selectedRow, selectedCol;
  final List<List<int>> solution;
  final void Function(int row, int col) onSelect;

  @override
  Widget build(BuildContext context) {
    final primary = Theme.of(context).colorScheme.primary;
    return AspectRatio(
      aspectRatio: 1,
      child: Container(
        decoration: BoxDecoration(
          color: Colors.white,
          border: Border.all(color: const Color(0xFF625B71), width: 1.8),
          borderRadius: BorderRadius.circular(5),
          boxShadow: [BoxShadow(color: Colors.black.withValues(alpha: .04), blurRadius: 14, offset: const Offset(0, 5))],
        ),
        child: Column(children: List.generate(9, (r) => Expanded(
          child: Row(children: List.generate(9, (c) {
            final selected = r == selectedRow && c == selectedCol;
            final sameLine = r == selectedRow || c == selectedCol;
            final sameBox = selectedRow != null && selectedCol != null &&
                r ~/ 3 == selectedRow! ~/ 3 && c ~/ 3 == selectedCol! ~/ 3;
            final sameNumber = selectedRow != null && selectedCol != null &&
                values[selectedRow!][selectedCol!] != null &&
                values[r][c] == values[selectedRow!][selectedCol!];
            final bg = selected
                ? primary.withValues(alpha: .25)
                : sameNumber ? primary.withValues(alpha: .17)
                : sameLine ? primary.withValues(alpha: .07)
                : sameBox ? const Color(0xFFF0EDF7)
                : Colors.white;
            final value = values[r][c];
            final wrong = value != null && !fixed[r][c] && value != solution[r][c];
            return Expanded(
              child: GestureDetector(
                onTap: () => onSelect(r, c),
                child: Container(
                  decoration: BoxDecoration(
                    color: bg,
                    border: Border(
                      right: BorderSide(color: c == 2 || c == 5 ? const Color(0xFF625B71) : Colors.grey.shade300, width: c == 2 || c == 5 ? 1.6 : .45),
                      bottom: BorderSide(color: r == 2 || r == 5 ? const Color(0xFF625B71) : Colors.grey.shade300, width: r == 2 || r == 5 ? 1.6 : .45),
                    ),
                  ),
                  child: Center(child: value == null ? null : FittedBox(
                    child: Text('$value', style: TextStyle(
                      fontSize: 22,
                      fontWeight: fixed[r][c] ? FontWeight.w800 : FontWeight.w600,
                      color: wrong ? Colors.red.shade600 : fixed[r][c] ? const Color(0xFF292633) : primary,
                    )),
                  )),
                ),
              ),
            );
          })),
        ))),
      ),
    );
  }
}
