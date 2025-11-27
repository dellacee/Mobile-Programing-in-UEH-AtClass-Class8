package com.example.buoi8.view

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.buoi8.R
import com.example.buoi8.model.Post
import com.example.buoi8.repository.APIPostRepository
import com.example.buoi8.viewmodel.PostViewModel
import com.example.buoi8.viewmodel.PostViewModelFactory

class MainActivity : AppCompatActivity() {
    private lateinit var viewModel: PostViewModel
    private lateinit var postAdapter: PostAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        postAdapter = PostAdapter(emptyList())
        recyclerView.adapter = postAdapter

        val viewModelFactory = PostViewModelFactory(APIPostRepository())
        viewModel = ViewModelProvider(
            this,
            viewModelFactory
        ).get(PostViewModel::class.java)
        viewModel.getPosts()
        viewModel.responseValue.observe(this, { response ->
            if (response.isSuccessful) {
                response.body()?.let {
                    postAdapter.setData(it)
                    Log.d("MainActivity", "Fetched ${it.size} posts")
                }
            } else {
                Log.d("MainActivity", "Failed to fetch posts")
            }
        })
    }
}

class PostAdapter(private var posts: List<Post>) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.post_item, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = posts[position]
        holder.userId.text = "User ID: ${post.userId}"
        holder.postId.text = "Post ID: ${post.id}"
        holder.postTitle.text = post.title
        holder.postBody.text = post.body
    }

    override fun getItemCount(): Int {
        return posts.size
    }

    fun setData(newPosts: List<Post>){
        posts = newPosts
        notifyDataSetChanged()
    }

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val userId: TextView = itemView.findViewById(R.id.userId)
        val postId: TextView = itemView.findViewById(R.id.postId)
        val postTitle: TextView = itemView.findViewById(R.id.postTitle)
        val postBody: TextView = itemView.findViewById(R.id.postBody)
    }
}