
import 'package:flutter/material.dart';

void main() {
  runApp(const MyApp());
}

// Класс заметки
class Note {
  int id;
  String text;
  bool isImportant;

  Note({
    required this.id,
    required this.text,
    this.isImportant = false,
  });
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(
          seedColor: Colors.deepPurple,
        ),
      ),
      home: const NotesPage(),
    );
  }
}

class NotesPage extends StatefulWidget {
  const NotesPage({super.key});

  @override
  State<NotesPage> createState() => _NotesPagesState();
}

class _NotesPagesState extends State<NotesPage> {
  final TextEditingController _controller =
      TextEditingController();

  final List<Note> _notes = [];

  int? _editingIndex;
  int _nextId = 0;

  // Сохранение новой заметки или изменение существующей
  void save() {
    final text = _controller.text.trim();

    if (text.isEmpty) return;

    setState(() {
      if (_editingIndex == null) {
        _notes.add(
          Note(
            id: _nextId++,
            text: text,
          ),
        );
      } else {
        _notes[_editingIndex!].text = text;
      }

      _controller.clear();
      _editingIndex = null;
    });
  }

  // Обычное нажатие: просмотр заметки
  void _showNote(Note note) {
    showDialog(
      context: context,
      builder: (dialogContext) {
        return AlertDialog(
          title: Text(
            note.isImportant
                ? '⭐ Важная заметка'
                : 'Заметка',
          ),
          content: Text(note.text),
          actions: [
            TextButton(
              onPressed: () {
                Navigator.pop(dialogContext);
              },
              child: const Text('Закрыть'),
            ),
          ],
        );
      },
    );
  }

  // Долгое нажатие: редактирование заметки
  Future<void> _editNote(Note note) async {
    final updatedText = await showDialog<String>(
      context: context,
      builder: (dialogContext) {
        return EditNoteDialog(
          initialText: note.text,
        );
      },
    );

    if (!mounted ||
        updatedText == null ||
        updatedText.isEmpty) {
      return;
    }

    setState(() {
      note.text = updatedText;
    });
  }

  // Двойное нажатие: отметить или снять важность
  void _toggleImportant(Note note) {
    setState(() {
      note.isImportant = !note.isImportant;
    });
  }

  // Удаление заметки
  void _deleteNote(Note note) {
    setState(() {
      _notes.removeWhere(
        (item) => item.id == note.id,
      );
    });
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Мои заметки'),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            // Поле ввода
            Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: _controller,
                    decoration: const InputDecoration(
                      hintText: 'Введите текст заметки',
                      border: OutlineInputBorder(),
                    ),
                    onSubmitted: (_) => save(),
                  ),
                ),
                const SizedBox(width: 8),
                ElevatedButton(
                  onPressed: save,
                  child: Text(
                    _editingIndex == null
                        ? 'Сохранить'
                        : 'Изменить',
                  ),
                ),
              ],
            ),

            const SizedBox(height: 20),

            // Список заметок
            Expanded(
              child: _notes.isEmpty
                  ? const Center(
                      child: Text('Пока нет заметок'),
                    )
                  : ListView.separated(
                      itemCount: _notes.length,
                      separatorBuilder: (context, index) {
                        return const SizedBox(height: 8);
                      },
                      itemBuilder: (context, index) {
                        final note = _notes[index];

                        return Dismissible(
                          key: ValueKey(note.id),

                          // Важную заметку можно свайпать
                          // в обе стороны.
                          // Обычную — только влево.
                          direction: note.isImportant
                              ? DismissDirection.horizontal
                              : DismissDirection.endToStart,

                          // Свайп вправо снимает важность
                          confirmDismiss: (direction) async {
                            if (direction ==
                                DismissDirection.startToEnd) {
                              setState(() {
                                note.isImportant = false;
                              });

                              return false;
                            }

                            return true;
                          },

                          // Свайп влево удаляет заметку
                          onDismissed: (direction) {
                            _deleteNote(note);
                          },

                          background: Container(
                            alignment: Alignment.centerLeft,
                            padding: const EdgeInsets.only(
                              left: 20,
                            ),
                            color: Colors.green,
                            child: const Icon(
                              Icons.check,
                              color: Colors.white,
                            ),
                          ),

                          secondaryBackground: Container(
                            alignment: Alignment.centerRight,
                            padding: const EdgeInsets.only(
                              right: 20,
                            ),
                            color: Colors.red,
                            child: const Icon(
                              Icons.delete,
                              color: Colors.white,
                            ),
                          ),

                          child: GestureDetector(
                            // Обычное нажатие
                            onTap: () => _showNote(note),

                            // Двойное нажатие
                            onDoubleTap: () {
                              _toggleImportant(note);
                            },

                            // Долгое нажатие
                            onLongPress: () {
                              _editNote(note);
                            },

                            child: Card(
                              color: note.isImportant
                                  ? Colors.amber.shade100
                                  : Colors.white,
                              child: ListTile(
                                title: Text(note.text),
                                trailing: note.isImportant
                                    ? const Icon(
                                        Icons.star,
                                        color: Colors.orange,
                                      )
                                    : const Icon(
                                        Icons.notes,
                                        color: Colors.grey,
                                      ),
                              ),
                            ),
                          ),
                        );
                      },
                    ),
            ),
          ],
        ),
      ),
    );
  }
}

// Отдельное окно редактирования заметки
class EditNoteDialog extends StatefulWidget {
  final String initialText;

  const EditNoteDialog({
    super.key,
    required this.initialText,
  });

  @override
  State<EditNoteDialog> createState() =>
      _EditNoteDialogState();
}

class _EditNoteDialogState extends State<EditNoteDialog> {
  late final TextEditingController _controller;

  @override
  void initState() {
    super.initState();

    _controller = TextEditingController(
      text: widget.initialText,
    );
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: const Text('Редактировать заметку'),
      content: TextField(
        controller: _controller,
        autofocus: true,
        maxLines: 4,
      ),
      actions: [
        TextButton(
          onPressed: () {
            Navigator.pop(context);
          },
          child: const Text('Отмена'),
        ),
        ElevatedButton(
          onPressed: () {
            Navigator.pop(
              context,
              _controller.text.trim(),
            );
          },
          child: const Text('Сохранить'),
        ),
      ],
    );
  }
}
