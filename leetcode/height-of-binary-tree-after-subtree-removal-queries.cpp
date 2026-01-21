#include <vector>
#include <unordered_map>
#include <iostream>

using namespace std;

// Definition for a binary tree node.
struct TreeNode {
    int val;
    TreeNode *left;
    TreeNode *right;
    TreeNode() : val(0), left(nullptr), right(nullptr) {}
    TreeNode(int x) : val(x), left(nullptr), right(nullptr) {}
    TreeNode(int x, TreeNode *left, TreeNode *right) : val(x), left(left), right(right) {}
};

class Solution {
public:
    vector<int> treeQueries(TreeNode* root, vector<int>& queries) {
        unordered_map<int, tuple<int, int, TreeNode*>> heights;
        const int m = queries.size();
        vector<int> result(m);

        preprocess(root, nullptr, heights);

        for (auto [k, value]: heights) {
            const auto [l, r, parent] = value;
            cout << "height at " << k << ": " << max(l, r) << endl;
        }

        for (int i=0; i<m; i++) {
            result[i] = getMaxHeight(heights, queries[i]);
        }

        return result;
    }

    void preprocess(TreeNode* node, TreeNode* parent, unordered_map<int, tuple<int, int, TreeNode*>>& heights) {
        if (!node) return;

        preprocess(node->left, node, heights);
        preprocess(node->right, node, heights);

        auto& tupleref = heights[node->val];
        get<2>(tupleref) = parent;

        if (node->left) {
            const auto [ll, lr, _] = heights[node->left->val];
            get<0>(tupleref) = max(ll, lr) + 1;
        }
        if (node->right) {
            const auto [rl, rr, _] = heights[node->right->val];
            get<1>(tupleref) = max(rl, rr) + 1;
        }
    }

    int getMaxHeight(unordered_map<int, tuple<int, int, TreeNode*>>& heights, int nodeValue) {
        bool included = true;
        int currentValue = nodeValue;
        auto [l, r, parent] = heights[currentValue];
        cout << "getMaxHeight(" << nodeValue << ")" << endl;
        while (parent != nullptr) {
            cout << "looking at: " << currentValue << endl;
            auto [pl, pr, grandparent] = heights[parent->val];
            int height = max(l, r);
            bool isLeft = parent->left && parent->left->val == currentValue;

            if (isLeft && pl < pr || !isLeft && pr > pl) {
                included = false;
            }
            // subtract contributing subtree height from parent
            if (isLeft && included) {
                cout << "included on left side of parent" << endl;
                pl -= height;
            } else if (included) {
                cout << "included on right side of parent" << endl;
                pr -= height;
            }

            l = pl;
            r = pr;
            currentValue = parent->val;
            parent = grandparent;
        }

        // cout << "max height with " << nodeValue << " removed: " << max(l, r) << endl;
        return max(l, r);
    }
};