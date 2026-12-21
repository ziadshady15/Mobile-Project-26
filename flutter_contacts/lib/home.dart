import 'package:flutter/material.dart';
import 'package:fluttertoast/fluttertoast.dart';
import 'contact.dart';
import 'details.dart';
import 'add_contact.dart';

class HomePage extends StatefulWidget {
  const HomePage({super.key});

  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> {
  // contacts list (in memory)
  final List<Contact> _contacts = [
    const Contact(name: 'Ahmed Ali', phone: '01012345678'),
    const Contact(name: 'Mona Hassan', phone: '01198765432'),
  ];

  void _showToast(String message) {
    Fluttertoast.showToast(
      msg: message,
      toastLength: Toast.LENGTH_SHORT,
      gravity: ToastGravity.CENTER,
    );
  }

  void _openAddPage() async {
    final newContact = await Navigator.push(
      context,
      MaterialPageRoute(builder: (context) => const AddContactPage()),
    );
    if (newContact != null) {
      setState(() {
        _contacts.add(newContact);
      });
      _showToast('Contact added: ${newContact.name}');
    }
  }

  void _openDetailsPage(int index) async {
    final deleted = await Navigator.push(
      context,
      MaterialPageRoute(
        builder: (context) => DetailsPage(contact: _contacts[index]),
      ),
    );
    if (deleted == true) {
      final name = _contacts[index].name;
      setState(() {
        _contacts.removeAt(index);
      });
      _showToast('Contact deleted: $name');
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text(
          'Contact Manager',
          style: TextStyle(fontWeight: FontWeight.bold),
        ),
        backgroundColor: const Color(0xFF6366F1),
        foregroundColor: Colors.white,
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            ElevatedButton(
              onPressed: _openAddPage,
              child: const Text('+ Add Contact'),
            ),
            const SizedBox(height: 16),
            Expanded(
              child: ListView.builder(
                itemCount: _contacts.length,
                itemBuilder: (context, index) {
                  return Card(
                    margin: const EdgeInsets.symmetric(vertical: 4),
                    child: ListTile(
                      title: Text(_contacts[index].name),
                      subtitle: Text(_contacts[index].phone),
                      onTap: () {
                        _openDetailsPage(index);
                      },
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
