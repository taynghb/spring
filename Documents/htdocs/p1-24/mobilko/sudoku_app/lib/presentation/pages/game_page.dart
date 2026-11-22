import 'dart:async';
import 'package:flutter/material.dart';
import '../../core/di/injection.dart';
import '../../domain/entities/sudoku_puzzle.dart';
import '../../domain/usecases/generate_sudoku.dart';
import '../widgets/sudoku_board.dart';

class GamePage extends StatefulWidget {
  const GamePage({super.key});

  @override
  State<GamePage> createState() => _GamePageState();
}

class _GamePageState extends State<GamePage> {
  SudokuPuzzle? _game;
  late List<List<int?>> _values;
  late List<List<bool>> _fixed;
  final List<_Move> _history = [];
  int? _selectedRow;
  int? _selectedCol;
  int _mistakes = 0;
  int _hints = 3;
  int _seconds = 0;
  String _difficulty = 'easy';
  bool _loading = true;
  String? _error;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _startTimer();
    _newGame();
  }

  void _startTimer() {
    _timer?.cancel();
    _timer = Timer.periodic(const Duration(seconds: 1), (_) {
      if (mounted && _game != null) setState(() => _seconds++);
    });
  }

  @override
  void dispose() {
    _timer?.cancel();
    super.dispose();
  }

  String get _time {
    final m = (_seconds ~/ 60).toString().padLeft(2, '0');
    final s = (_seconds % 60).toString().padLeft(2, '0');
    return '$m:$s';
  }

  Future<void> _newGame({bool confirm = false}) async {
    if (confirm && _game != null) {
      final ok = await showDialog<bool>(
        context: context,
        builder: (context) => AlertDialog(
          title: const Text('Start a new game?'),
          content: const Text('Your current progress will be lost.'),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('New game')),
          ],
        ),
      );
      if (ok != true) return;
    }
    setState(() { _loading = true; _error = null; });
    try {
      final game = await getIt<GenerateSudoku>()(_difficulty);
      if (!mounted) return;
      setState(() {
        _game = game;
        _values = game.puzzle.map((row) => List<int?>.from(row)).toList();
        _fixed = game.puzzle.map((row) => row.map((v) => v != null).toList()).toList();
        _history.clear();
        _selectedRow = null;
        _selectedCol = null;
        _mistakes = 0;
        _hints = 3;
        _seconds = 0;
        _loading = false;
      });
    } catch (e) {
      if (!mounted) return;
      setState(() { _loading = false; _error = _friendlyError(e); });
    }
  }

  String _friendlyError(Object e) {
    final text = e.toString();
    if (text.contains('401') || text.contains('403')) {
      return 'API key is invalid or access was denied. Check API_NINJAS_KEY.';
    }
    if (text.contains('429')) return 'API limit reached. Please try again later.';
    if (text.contains('SocketException') || text.contains('connection')) {
      return 'No internet connection. Check your network and retry.';
    }
    return 'Could not load a puzzle. Please try again.';
  }

  void _select(int row, int col) {
    if (_fixed[row][col]) {
      setState(() { _selectedRow = row; _selectedCol = col; });
      return;
    }
    setState(() { _selectedRow = row; _selectedCol = col; });
  }

  void _enterNumber(int? number) {
    final r = _selectedRow, c = _selectedCol;
    if (r == null || c == null || _fixed[r][c] || _game == null) return;
    final old = _values[r][c];
    if (old == number) return;
    if (number != null && number != _game!.solution[r][c]) {
      setState(() => _mistakes++);
    }
    setState(() {
      _history.add(_Move(r, c, old));
      _values[r][c] = number;
    });
    _checkWin();
  }

  void _undo() {
    if (_history.isEmpty) return;
    final move = _history.removeLast();
    setState(() => _values[move.row][move.col] = move.previous);
  }

  void _hint() {
    final r = _selectedRow, c = _selectedCol;
    if (r == null || c == null || _fixed[r][c] || _game == null || _hints == 0) return;
    final correct = _game!.solution[r][c];
    if (_values[r][c] == correct) return;
    setState(() {
      _history.add(_Move(r, c, _values[r][c]));
      _values[r][c] = correct;
      _hints--;
    });
    _checkWin();
  }

  void _checkWin() {
    if (_game == null) return;
    final complete = _values.every((row) => row.every((v) => v != null));
    if (complete && _values.asMap().entries.every((entry) =>
        entry.value.asMap().entries.every((cell) =>
            cell.value == _game!.solution[entry.key][cell.key]))) {
      _timer?.cancel();
      Future.microtask(() {
        if (!mounted) return;
        showDialog<void>(
          context: context,
          barrierDismissible: false,
          builder: (context) => AlertDialog(
            icon: const Icon(Icons.emoji_events_rounded, size: 48, color: Color(0xFFE6A23C)),
            title: const Text('Puzzle solved!'),
            content: Text('Great work! Your time: $_time'),
            actions: [
              FilledButton(onPressed: () { Navigator.pop(context); _newGame(); }, child: const Text('Play again')),
            ],
          ),
        );
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Text('SUDOKU', style: TextStyle(fontWeight: FontWeight.w900, letterSpacing: 2)),
          Text('Train your brain', style: TextStyle(fontSize: 12, color: Colors.grey, letterSpacing: 0)),
        ]),
        actions: [
          IconButton(tooltip: 'New game', onPressed: _loading ? null : () => _newGame(confirm: true),
            icon: const Icon(Icons.refresh_rounded)),
          const SizedBox(width: 8),
        ],
      ),
      body: SafeArea(
        child: _loading
          ? const Center(child: Column(mainAxisSize: MainAxisSize.min, children: [
              CircularProgressIndicator(), SizedBox(height: 16), Text('Generating your puzzle...'),
            ]))
          : _error != null
            ? _ErrorView(message: _error!, onRetry: _newGame)
            : _game == null
              ? const Center(child: Text('No puzzle loaded'))
              : _buildGame(),
      ),
    );
  }

  Widget _buildGame() {
    return LayoutBuilder(builder: (context, constraints) {
      return SingleChildScrollView(
        padding: const EdgeInsets.fromLTRB(16, 8, 16, 20),
        child: ConstrainedBox(
          constraints: BoxConstraints(minHeight: constraints.maxHeight),
          child: Column(children: [
            Row(children: [
              Expanded(child: _StatCard(icon: Icons.timer_outlined, label: 'TIME', value: _time)),
              const SizedBox(width: 10),
              Expanded(child: _StatCard(icon: Icons.close_rounded, label: 'MISTAKES', value: '$_mistakes / 3')),
              const SizedBox(width: 10),
              Expanded(child: _StatCard(icon: Icons.lightbulb_outline, label: 'HINTS', value: '$_hints')),
            ]),
            const SizedBox(height: 18),
            Row(children: [
              const Text('Difficulty', style: TextStyle(fontWeight: FontWeight.w700, fontSize: 15)),
              const Spacer(),
              DropdownButton<String>(
                value: _difficulty,
                underline: const SizedBox(),
                borderRadius: BorderRadius.circular(14),
                items: const [
                  DropdownMenuItem(value: 'easy', child: Text('Easy')),
                  DropdownMenuItem(value: 'medium', child: Text('Medium')),
                  DropdownMenuItem(value: 'hard', child: Text('Hard')),
                ],
                onChanged: (v) {
                  if (v == null) return;
                  setState(() => _difficulty = v);
                  _newGame(confirm: true);
                },
              ),
            ]),
            const SizedBox(height: 8),
            SudokuBoard(
              values: _values,
              fixed: _fixed,
              selectedRow: _selectedRow,
              selectedCol: _selectedCol,
              solution: _game!.solution,
              onSelect: _select,
            ),
            const SizedBox(height: 14),
            Row(children: [
              Expanded(child: _ActionButton(icon: Icons.undo_rounded, label: 'Undo', onTap: _undo)),
              const SizedBox(width: 8),
              Expanded(child: _ActionButton(icon: Icons.backspace_outlined, label: 'Erase', onTap: () => _enterNumber(null))),
              const SizedBox(width: 8),
              Expanded(child: _ActionButton(icon: Icons.lightbulb_outline, label: 'Hint', onTap: _hint)),
            ]),
            const SizedBox(height: 16),
            _NumberPad(onNumber: _enterNumber),
            const SizedBox(height: 12),
            Text('Select a cell, then tap a number', style: TextStyle(color: Colors.grey.shade600, fontSize: 12)),
          ]),
        ),
      );
    });
  }
}

class _Move {
  _Move(this.row, this.col, this.previous);
  final int row, col;
  final int? previous;
}

class _StatCard extends StatelessWidget {
  const _StatCard({required this.icon, required this.label, required this.value});
  final IconData icon;
  final String label, value;
  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.symmetric(vertical: 12, horizontal: 8),
    decoration: BoxDecoration(color: Colors.white, borderRadius: BorderRadius.circular(16)),
    child: Column(children: [
      Icon(icon, size: 17, color: Theme.of(context).colorScheme.primary),
      const SizedBox(height: 5),
      Text(label, style: TextStyle(fontSize: 9, color: Colors.grey.shade600, fontWeight: FontWeight.w700, letterSpacing: .8)),
      const SizedBox(height: 3),
      Text(value, style: const TextStyle(fontSize: 17, fontWeight: FontWeight.w800, fontFeatures: [])),
    ]),
  );
}

class _ActionButton extends StatelessWidget {
  const _ActionButton({required this.icon, required this.label, required this.onTap});
  final IconData icon;
  final String label;
  final VoidCallback onTap;
  @override
  Widget build(BuildContext context) => OutlinedButton.icon(
    onPressed: onTap,
    icon: Icon(icon, size: 17),
    label: Text(label),
    style: OutlinedButton.styleFrom(padding: const EdgeInsets.symmetric(vertical: 12), shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(13))),
  );
}

class _NumberPad extends StatelessWidget {
  const _NumberPad({required this.onNumber});
  final ValueChanged<int?> onNumber;
  @override
  Widget build(BuildContext context) => Row(
    children: List.generate(9, (i) => Expanded(
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 1.5),
        child: Material(
          color: Theme.of(context).colorScheme.primaryContainer,
          borderRadius: BorderRadius.circular(9),
          child: InkWell(
            borderRadius: BorderRadius.circular(9),
            onTap: () => onNumber(i + 1),
            child: SizedBox(height: 43, child: Center(child: Text('${i + 1}', style: TextStyle(fontSize: 17, fontWeight: FontWeight.w800, color: Theme.of(context).colorScheme.onPrimaryContainer)))),
          ),
        ),
      ),
    )),
  );
}

class _ErrorView extends StatelessWidget {
  const _ErrorView({required this.message, required this.onRetry});
  final String message;
  final VoidCallback onRetry;
  @override
  Widget build(BuildContext context) => Center(child: Padding(
    padding: const EdgeInsets.all(28),
    child: Column(mainAxisSize: MainAxisSize.min, children: [
      const Icon(Icons.wifi_off_rounded, size: 48, color: Colors.grey),
      const SizedBox(height: 16),
      Text(message, textAlign: TextAlign.center),
      const SizedBox(height: 16),
      FilledButton.icon(onPressed: onRetry, icon: const Icon(Icons.refresh), label: const Text('Try again')),
    ]),
  ));
}
