import 'dart:io';

import 'package:captureapp/screens/camera_page.dart';
import 'package:captureapp/utils/my_channel.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:photo_view/photo_view.dart';

class ImageView extends StatefulWidget {
  const ImageView({Key? key}) : super(key: key);

  @override
  State<ImageView> createState() => _ImageViewState();
}

class _ImageViewState extends State<ImageView> {
  String imagePath = '';

  @override
  void initState() {
    _init();
    super.initState();
  }

  _init() async {
    var dir = Directory("/storage/emulated/0/DCIM/Screenshots");
    var files = dir.listSync();

    var list = files.where((element) {
      var length = File(element.path).lengthSync();
      print(length);
      return length > 0 && element.path.split('/').last.contains("myscreen");
    }).toList();
    imagePath = list.last.path;
    setState(() {});
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: Colors.white,
      // floatingActionButton: FloatingActionButton(
      //   onPressed: () {
      //     _init();
      //   },
      //   child: const Icon(Icons.edit),
      // ),
      body: SafeArea(
        child: Stack(
          children: [
            Builder(
              builder: (context) {
                if (imagePath == '') {
                  return Container();
                }
                return Stack(
                  children: [
                    Column(
                      children: [
                        Container(
                          height: 60,
                          color: Colors.yellow,
                          width: MediaQuery.of(context).size.width,
                          alignment: Alignment.center,
                          child: const Text("Banner Ad"),
                        ),
                        Expanded(
                          child: Center(
                              child: Padding(
                            padding: EdgeInsets.zero,
                            // padding: const EdgeInsets.all(8.0),
                            child: PhotoView(
                                // initialScale: ,
                                // initialScale: 0.25,
                                imageProvider: FileImage(File(imagePath))),
                          )),
                        ),
                      ],
                    ),
                    Container(
                      height: 60,
                      child: IconButton(
                        onPressed: () {
                          // // Navigator.pop(context);
                          // SystemNavigator.pop();
                          // exit(0);
                          SystemChannels.platform
                              .invokeMethod('SystemNavigator.pop');
                        },
                        icon: const Icon(Icons.arrow_back),
                      ),
                    )
                  ],
                );
              },
            ),
            Positioned(
              bottom: 0,
              left: 0,
              right: 0,
              child: GestureDetector(
                onDoubleTap: () async {
                  final result = await Navigator.push(context,
                      MaterialPageRoute(builder: (_) => const CameraPage()));
                  if (result != null) {
                    await _init();
                  }
                },
                child: Container(
                  padding: const EdgeInsets.symmetric(vertical: 14),
                  color: Colors.transparent,
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Container(
                        margin: const EdgeInsets.symmetric(horizontal: 3),
                        width: 12,
                        height: 12,
                        decoration: const BoxDecoration(
                          color: Colors.white,
                          shape: BoxShape.circle,
                        ),
                      ),
                      Container(
                        width: 12,
                        height: 12,
                        margin: const EdgeInsets.symmetric(horizontal: 3),
                        decoration: const BoxDecoration(
                          color: Colors.white,
                          shape: BoxShape.circle,
                        ),
                      ),
                      Container(
                        width: 12,
                        height: 12,
                        margin: const EdgeInsets.symmetric(horizontal: 3),
                        decoration: const BoxDecoration(
                          color: Colors.white,
                          shape: BoxShape.circle,
                        ),
                      )
                    ],
                  ),
                ),
              ),
            )
          ],
        ),
      ),
    );
  }
}
