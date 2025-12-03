package com.example.retrofitdemo

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.liveData
import retrofit2.Response

class MainActivity : ComponentActivity() {
    private lateinit var retService: AlbumService
    private lateinit var textView: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main_activity)
        textView = findViewById<TextView>(R.id.textView)
        retService = RetrofitInstance.getRetrofitInstance()
            .create(AlbumService::class.java)
        getRequestWithQueryParameters()
        getRequestWithPathParameters()
        uploadAlbum()
    }

    private fun getRequestWithQueryParameters() {
        val responseLiveData: LiveData<Response<Album>> = liveData {
            val response = retService.getSortedAlbums(3)
            emit(response)
        }
        responseLiveData.observe(this, Observer {
            val albumList = it.body()?.listIterator()
            if(albumList != null) {
                while(albumList.hasNext()) {
                    val albumItem = albumList.next()
                    Log.i("MYTAG", albumItem.title)
                    val result = " " + "Album Title : ${albumItem.title}"+"\n"+
                            " " + "Album id : ${albumItem.id}"+"\n"+
                            " " + "User id : ${albumItem.userId}"+"\nn\n"
                    textView.append(result)
                }
            }
        })
    }

    private fun getRequestWithPathParameters() {
        val responseLiveData1: LiveData<Response<AlbumItem>> = liveData {
            val response = retService.getAlbum(4)
            emit(response)
        }

        responseLiveData1.observe(this, Observer {
            val album: AlbumItem = it.body()?: AlbumItem(0, "", 0)
            Toast.makeText(applicationContext, album.title, Toast.LENGTH_LONG).show()
        })
    }

    private fun uploadAlbum() {
        val album = AlbumItem(0, "My Album", 3)
        val postResponse: LiveData<Response<AlbumItem>> = liveData {
            val response = retService.uploadAlbum(album)
            emit(response)
        }

        postResponse.observe(this, Observer {
            val receivedAlbumsItem: AlbumItem? = it.body()
            Toast.makeText(applicationContext, receivedAlbumsItem?.title, Toast.LENGTH_LONG).show()
        })
    }
}